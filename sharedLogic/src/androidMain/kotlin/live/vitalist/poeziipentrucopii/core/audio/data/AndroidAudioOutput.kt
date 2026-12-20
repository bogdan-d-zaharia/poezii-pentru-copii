package live.vitalist.poeziipentrucopii.core.audio.data

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Handler
import android.os.Looper
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.withTimeoutOrNull
import live.vitalist.poeziipentrucopii.core.audio.domain.AudioOutput
import live.vitalist.poeziipentrucopii.core.audio.domain.PcmAudio

/** Called on the main thread. Each playback owns exactly one static track. */
class AndroidAudioOutput : AudioOutput {
    private var active: AudioTrack? = null
    private var completion: CompletableDeferred<Unit>? = null

    override suspend fun play(audio: PcmAudio) {
        stop()
        val track = createTrack(audio)
        active = track
        val done = CompletableDeferred<Unit>()
        completion = done
        try {
            val samples = audio.samples
            val written = track.write(samples, 0, samples.size, AudioTrack.WRITE_BLOCKING)
            check(written == samples.size) { "AudioTrack write returned $written" }
            track.setPlaybackPositionUpdateListener(object : AudioTrack.OnPlaybackPositionUpdateListener {
                override fun onMarkerReached(track: AudioTrack) { done.complete(Unit) }
                override fun onPeriodicNotification(track: AudioTrack) = Unit
            }, Handler(Looper.getMainLooper()))
            check(track.setNotificationMarkerPosition(audio.frames) == AudioTrack.SUCCESS)
            track.play()
            // The buffer bounds playback even on devices that miss the final marker.
            withTimeoutOrNull(audio.frames * 1000L / audio.sampleRate + 500L) { done.await() }
        } finally {
            if (active === track) stop()
        }
    }

    override fun stop() {
        val track = active ?: return
        active = null
        track.setPlaybackPositionUpdateListener(null)
        track.release()
        completion?.complete(Unit)
        completion = null
    }

    private fun createTrack(audio: PcmAudio): AudioTrack {
        val mask = when (audio.channels) {
            1 -> AudioFormat.CHANNEL_OUT_MONO
            2 -> AudioFormat.CHANNEL_OUT_STEREO
            else -> error("Unsupported channel count: ${audio.channels}")
        }
        val format = AudioFormat.Builder()
            .setSampleRate(audio.sampleRate)
            .setChannelMask(mask)
            .setEncoding(AudioFormat.ENCODING_PCM_FLOAT)
            .build()
        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .build()
        return AudioTrack.Builder()
            .setAudioAttributes(attributes)
            .setAudioFormat(format)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .setBufferSizeInBytes(audio.samples.size * Float.SIZE_BYTES)
            .build()
    }
}
