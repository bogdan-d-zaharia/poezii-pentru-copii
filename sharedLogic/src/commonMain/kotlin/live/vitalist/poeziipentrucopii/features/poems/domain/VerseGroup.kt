package live.vitalist.poeziipentrucopii.features.poems.domain

data class VerseGroup(
    val range: IntRange,
    val text: String,
)

fun buildVerseGroups(verses: List<String>, size: Int): List<VerseGroup> {
    return verses.indices.step(size).map { first ->
        val last = minOf(first + size, verses.size) - 1
        VerseGroup(first..last, verses.subList(first, last + 1).joinToString(" "))
    }
}
