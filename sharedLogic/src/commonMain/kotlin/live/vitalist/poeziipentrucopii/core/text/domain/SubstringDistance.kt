package live.vitalist.poeziipentrucopii.core.text.domain

/** Minimum edit distance to any contiguous substring, ignoring extra words on either side. */
internal fun bestSubstringDistance(pattern: String, text: String): Int {
    var previous = IntArray(text.length + 1)
    var current = IntArray(text.length + 1)
    for (i in 1..pattern.length) {
        current[0] = i
        for (j in 1..text.length) {
            val cost = if (pattern[i - 1] == text[j - 1]) 0 else 1
            current[j] = minOf(previous[j] + 1, current[j - 1] + 1, previous[j - 1] + cost)
        }
        val spare = previous
        previous = current
        current = spare
    }
    return previous.min()
}
