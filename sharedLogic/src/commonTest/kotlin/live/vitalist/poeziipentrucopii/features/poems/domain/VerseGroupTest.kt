package live.vitalist.poeziipentrucopii.features.poems.domain

import kotlin.test.Test
import kotlin.test.assertEquals

class VerseGroupTest {
    private val verses = listOf("a", "b", "c", "d", "e")

    @Test
    fun includesPartialFinalGroup() {
        val groups = buildVerseGroups(verses, 4)
        assertEquals(VerseGroup(0..3, "a b c d"), groups.first())
        assertEquals(VerseGroup(4..4, "e"), groups.last())
    }
}
