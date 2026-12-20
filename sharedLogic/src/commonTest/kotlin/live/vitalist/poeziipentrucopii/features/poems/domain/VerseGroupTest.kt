package live.vitalist.poeziipentrucopii.features.poems.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class VerseGroupTest {
    private val verses = listOf("a", "b", "c", "d", "e")

    @Test
    fun includesPartialFinalGroupAndKeepsInternalPauses() {
        val groups = buildVerseGroups(verses, listOf(20, 40, 60, 80, 100), 4)
        assertEquals(VerseGroup(0..3, "a b c d", AudioInterval(0, 80)), groups.first())
        assertEquals(VerseGroup(4..4, "e", AudioInterval(80, 100)), groups.last())
    }

    @Test
    fun missingOrUnorderedTimingsStillAllowTextPractice() {
        for (ends in listOf(emptyList(), listOf(1), listOf(1, 3, 2, 4, 5))) {
            val groups = buildVerseGroups(verses, ends, 2)
            assertEquals(3, groups.size)
            assertNull(groups.first().audio)
        }
    }
}
