package live.vitalist.poeziipentrucopii.core.audio.data

import live.vitalist.poeziipentrucopii.core.audio.domain.PcmAudio

fun PcmAudio.segment(
    startMs: Int = 0,
    endMs: Int? = null,
    fadeInMs: Int = 5,
    fadeOutMs: Int = 15,
): PcmAudio? {
    val start = frameAt(startMs)
    val end = endMs?.let(::frameAt) ?: frames
    if (start >= end) return null

    val count = end - start
    val copy = samples.copyOfRange(start * channels, end * channels)
    fun fade(length: Int, reverse: Boolean) {
        val size = length.coerceAtMost(count / 2)
        for (i in 0 until size) {
            val gain = i.toFloat() / (size - 1).coerceAtLeast(1)
            val frame = if (reverse) count - 1 - i else i
            val offset = frame * channels
            for (channel in 0 until channels) copy[offset + channel] *= gain
        }
    }
    fade(frameAt(fadeInMs), false)
    fade(frameAt(fadeOutMs), true)
    return PcmAudio(copy, sampleRate, channels)
}
