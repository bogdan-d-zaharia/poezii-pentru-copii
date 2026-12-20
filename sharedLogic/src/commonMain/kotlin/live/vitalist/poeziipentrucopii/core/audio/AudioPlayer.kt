package live.vitalist.poeziipentrucopii.core.audio

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import live.vitalist.poeziipentrucopii.core.audio.data.segment
import live.vitalist.poeziipentrucopii.core.audio.domain.AudioDecoder
import live.vitalist.poeziipentrucopii.core.audio.domain.AudioOutput
import live.vitalist.poeziipentrucopii.core.audio.domain.PcmAudio
import live.vitalist.poeziipentrucopii.core.audio.domain.PcmCache

class AudioPlayer(
    private val decoder: AudioDecoder,
    private val output: AudioOutput,
    private val cache: PcmCache? = null,
) {
    private var original: PcmAudio? = null

    suspend fun prepare(sha256: String, download: suspend () -> ByteArray) {
        release()
        val decoded = cache?.read(sha256) ?: decoder.decode(download()).also {
            cache?.write(sha256, it)
        }
        currentCoroutineContext().ensureActive()
        original = decoded
    }

    suspend fun playSegment(
        startMs: Int = 0,
        endMs: Int? = null,
        fadeInMs: Int = 5,
        fadeOutMs: Int = 15,
    ) {
        val source = original ?: return
        val clip = withContext(Dispatchers.Default) {
            source.segment(startMs, endMs, fadeInMs, fadeOutMs)
        } ?: return
        if (original === source) output.play(clip)
    }

    fun release() {
        output.stop()
        original = null
    }
}
