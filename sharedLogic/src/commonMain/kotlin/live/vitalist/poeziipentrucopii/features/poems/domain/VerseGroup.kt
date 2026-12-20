package live.vitalist.poeziipentrucopii.features.poems.domain

data class AudioInterval(val startMs: Int, val endMs: Int)

data class VerseGroup(
    val range: IntRange,
    val text: String,
    val audio: AudioInterval?,
)

fun buildVerseGroups(verses: List<String>, ends: List<Int>, size: Int): List<VerseGroup> {
    val timed = ends.size == verses.size && ends.firstOrNull()?.let { it > 0 } == true &&
        ends.zipWithNext().all { (first, second) -> first < second }

    return verses.indices.step(size).map { first ->
        val last = minOf(first + size, verses.size) - 1
        val interval = if (timed) AudioInterval(ends.getOrNull(first - 1) ?: 0, ends[last]) else null
        VerseGroup(first..last, verses.subList(first, last + 1).joinToString(" "), interval)
    }
}
