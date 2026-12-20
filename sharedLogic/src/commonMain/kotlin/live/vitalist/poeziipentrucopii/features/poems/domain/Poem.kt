package live.vitalist.poeziipentrucopii.features.poems.domain

data class PoemHeader(
    val poemId: String,
    val title: String,
    val description: String? = null,
    val author: String? = null,
    val source: String? = null,
    val imageUrl: String? = null,
    val version: Int = 1,
)

data class PoemAudio(
    val voiceId: String,
    val audioUrl: String,
    val sha256: String,
    val verseEndMs: List<Int> = emptyList(),
)

data class PoemContent(
    val poem: String,
    val backgroundImageUrl: String? = null,
    val audios: List<PoemAudio> = emptyList(),
)

data class PoemDetail(
    val header: PoemHeader,
    val content: PoemContent,
)

data class Section(
    val sectionId: String,
    val title: String,
    val poems: List<PoemHeader>,
)
