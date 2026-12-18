package live.vitalist.poeziipentrucopii.features.poems.presentation.controllers

import live.vitalist.poeziipentrucopii.features.poems.domain.VerseState

enum class PracticePhase { IDLE, LISTENING }

data class PracticeState(
    val verseCount: Int,
    val index: Int = 0,
    val phase: PracticePhase = PracticePhase.IDLE,
) {
    init {
        require(verseCount >= 0)
        require(index in 0..groupCount)
    }

    val groupCount: Int get() = verseCount
    val finished: Boolean get() = index == groupCount

    fun verseState(verseIndex: Int): VerseState = when {
        verseIndex < index -> VerseState.READ
        verseIndex == index -> VerseState.ACTIVE
        else -> VerseState.UNREAD
    }

    fun moveTo(group: Int) = copy(
        index = group.coerceIn(0, groupCount),
        phase = PracticePhase.IDLE,
    )

    fun replay() = moveTo(if (finished) 0 else index)
    fun advance() = moveTo(index + 1)
}
