package live.vitalist.poeziipentrucopii.core.audio

import live.vitalist.poeziipentrucopii.core.audio.data.segment
import live.vitalist.poeziipentrucopii.core.audio.domain.PcmAudio
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PcmSegmentTest {
    @Test
    fun iarnaSecondVerseHasExclusiveEnd() {
        val audio = PcmAudio(FloatArray(200_000) { it.toFloat() }, 44_100, 1)
        val verse = requireNotNull(audio.segment(1940, 4110, 0, 0))
        assertEquals(85_554f, verse.samples.first())
        assertEquals(181_250f, verse.samples.last())
        assertEquals(181_251f, audio.segment(4110, 4200, 0, 0)?.samples?.first())
    }

    @Test
    fun fadesAffectOnlyTheCopyAndRespectStereoFrames() {
        val original = FloatArray(20) { 1f }
        val audio = PcmAudio(original, 1000, 2)
        val faded = requireNotNull(audio.segment(1, 9, 3, 3))
        assertContentEquals(
            floatArrayOf(0f, 0f, 0.5f, 0.5f, 1f, 1f, 1f, 1f, 1f, 1f, 1f, 1f, 0.5f, 0.5f, 0f, 0f),
            faded.samples,
        )
        assertContentEquals(FloatArray(20) { 1f }, original)
        assertContentEquals(original, audio.segment(fadeInMs = 0, fadeOutMs = 0)?.samples)
    }

    @Test
    fun handlesMissingEndAndOutOfBoundsTimestamps() {
        val audio = PcmAudio(FloatArray(4800), 48_000, 1)
        assertEquals(4800, audio.segment()?.frames)
        assertEquals(2400, audio.segment(50, 105)?.frames)
        assertNull(audio.segment(100, 105))
        assertNull(audio.segment(60, 30))
    }
}
