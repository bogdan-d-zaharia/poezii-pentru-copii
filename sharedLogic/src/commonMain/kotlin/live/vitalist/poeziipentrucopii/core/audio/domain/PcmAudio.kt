package live.vitalist.poeziipentrucopii.core.audio.domain

/** Interleaved float samples. A frame contains one sample per channel. */
class PcmAudio(val samples: FloatArray, val sampleRate: Int, val channels: Int) {
    init {
        require(sampleRate > 0 && channels > 0)
        require(samples.isNotEmpty() && samples.size % channels == 0)
    }

    val frames = samples.size / channels

    fun frameAt(ms: Int): Int =
        ((ms.toLong() * sampleRate + 500) / 1000).coerceIn(0, frames.toLong()).toInt()
}

fun interface AudioDecoder {
    suspend fun decode(encoded: ByteArray): PcmAudio
}

interface AudioOutput {
    /** Suspends until playback finishes. Cancellation stops playback. */
    suspend fun play(audio: PcmAudio)
    fun stop()
}

interface PcmCache {
    suspend fun read(sha256: String): PcmAudio?
    suspend fun write(sha256: String, audio: PcmAudio)
}
