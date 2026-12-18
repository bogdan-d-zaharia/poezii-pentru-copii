package live.vitalist.poeziipentrucopii.features.poems.presentation.controllers

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import live.vitalist.poeziipentrucopii.features.poems.domain.VerseState

class PracticeStateTest {
    @Test
    fun marksTheCurrentVerseAndRestartsAfterTheLastOne() {
        val state = PracticeState(3).advance()
        assertEquals(VerseState.READ, state.verseState(0))
        assertEquals(VerseState.ACTIVE, state.verseState(1))
        assertEquals(VerseState.UNREAD, state.verseState(2))
        val finished = state.advance().advance()
        assertTrue(finished.finished)
        assertEquals(0, finished.replay().index)
    }
}
