package live.vitalist.poeziipentrucopii.features.poems.domain

import live.vitalist.poeziipentrucopii.core.text.domain.bestSubstringDistance

private const val MAX_ERROR_PERCENT = 30
private const val MIN_ALLOWED_EDITS = 2
private const val LAST_WORD_MARGIN = 4
private const val LAST_WORD_EDIT_DIVISOR = 3
private const val MIN_LAST_WORD_EDITS = 1

class VerseMatcher(expectedVerse: String) {
    private val words = normalizeWords(expectedVerse)
    private val expected = words.joinToString("")
    private val lastWord = words.lastOrNull().orEmpty()
    private val allowedEdits = (expected.length * MAX_ERROR_PERCENT / 100).coerceAtLeast(MIN_ALLOWED_EDITS)
    private val endingEdits = (lastWord.length / LAST_WORD_EDIT_DIVISOR).coerceAtLeast(MIN_LAST_WORD_EDITS)

    fun matches(candidates: List<String>): Boolean {
        if (expected.isEmpty()) return false
        return candidates.any(::matchesCandidate)
    }

    private fun matchesCandidate(candidate: String): Boolean {
        val spoken = normalizeWords(candidate).joinToString("")
        if (spoken.isEmpty() || spoken.length < expected.length - allowedEdits) return false
        val ending = spoken.takeLast(lastWord.length + LAST_WORD_MARGIN)
        if (bestSubstringDistance(lastWord, ending) > endingEdits) return false
        return bestSubstringDistance(expected, spoken) <= allowedEdits
    }
}
