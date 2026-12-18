package live.vitalist.poeziipentrucopii.features.poems.presentation.controllers

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import live.vitalist.poeziipentrucopii.features.poems.domain.VerseState

class PracticeStateTest {
    @Test
    fun marksOnlyCurrentGroupActiveIncludingPartialLastGroup() {
        val state = PracticeState(5, groupSize = 2, index = 1)
        assertEquals(VerseState.READ, state.verseState(1))
        assertEquals(VerseState.ACTIVE, state.verseState(2))
        assertEquals(VerseState.ACTIVE, state.verseState(3))
        assertEquals(VerseState.UNREAD, state.verseState(4))
        assertEquals(VerseState.ACTIVE, state.advance().verseState(4))
        assertEquals(VerseState.READ, state.advance().advance().verseState(4))
    }

    @Test
    fun keepsCurrentVerseInSelectionAndRestartsAfterLastGroup() {
        val state = PracticeState(9).moveTo(5).select(4)
        assertEquals(1, state.index)
        assertEquals(3, state.groupCount)
        val finished = state.advance().advance()
        assertTrue(finished.finished)
        assertEquals(0, finished.replay().index)
        assertEquals(0, finished.select(2).index)
    }
}
