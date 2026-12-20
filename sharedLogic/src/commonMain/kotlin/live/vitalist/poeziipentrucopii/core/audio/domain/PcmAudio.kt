package live.vitalist.poeziipentrucopii.core.audio.domain

/** Interleaved float samples. A frame contains one sample per channel. */
class PcmAudio(val samples: FloatArray, val sampleRate: Int, val channels: Int) {
    init {
        require(sampleRate > 0 && channels > 0)
        require(samples.isNotEmpty() && samples.size % channels == 0)
    }

    val frames = samples.size / channels

}

fun interface AudioDecoder {
    suspend fun decode(encoded: ByteArray): PcmAudio
}

interface AudioOutput {
    /** Suspends until playback finishes. Cancellation stops playback. */
    suspend fun play(audio: PcmAudio)
    fun stop()
}
