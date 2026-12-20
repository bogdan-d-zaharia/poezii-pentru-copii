package live.vitalist.poeziipentrucopii.core.audio

import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import live.vitalist.poeziipentrucopii.core.audio.domain.AudioDecoder
import live.vitalist.poeziipentrucopii.core.audio.domain.AudioOutput
import live.vitalist.poeziipentrucopii.core.audio.domain.PcmAudio

class AudioPlayer(
    private val decoder: AudioDecoder,
    private val output: AudioOutput,
) {
    private var original: PcmAudio? = null

    suspend fun prepare(download: suspend () -> ByteArray) {
        release()
        val decoded = decoder.decode(download())
        currentCoroutineContext().ensureActive()
        original = decoded
    }

    suspend fun play() {
        val audio = original ?: return
        output.play(audio)
    }

    fun release() {
        output.stop()
        original = null
    }
}
