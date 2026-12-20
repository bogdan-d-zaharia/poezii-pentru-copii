package live.vitalist.poeziipentrucopii.features.poems.presentation.controllers

import live.vitalist.poeziipentrucopii.features.poems.domain.VerseState

enum class PracticePhase { IDLE, PLAYING, LISTENING }

data class PracticeState(
    val verseCount: Int,
    val groupSize: Int = 1,
    val index: Int = 0,
    val phase: PracticePhase = PracticePhase.IDLE,
) {
    init {
        require(verseCount >= 0 && groupSize in listOf(1, 2, 4))
        require(index in 0..groupCount)
    }

    val groupCount: Int get() = (verseCount + groupSize - 1) / groupSize
    val finished: Boolean get() = index == groupCount

    fun verseState(verseIndex: Int): VerseState = when {
        verseIndex < index * groupSize -> VerseState.READ
        verseIndex < (index + 1) * groupSize -> VerseState.ACTIVE
        else -> VerseState.UNREAD
    }

    fun select(size: Int): PracticeState {
        val firstVerse = if (finished) 0 else index * groupSize
        return PracticeState(verseCount, size, firstVerse / size)
    }

    fun moveTo(group: Int) = copy(
        index = group.coerceIn(0, groupCount),
        phase = PracticePhase.IDLE,
    )

    fun replay() = moveTo(if (finished) 0 else index)
    fun advance() = moveTo(index + 1)
}
