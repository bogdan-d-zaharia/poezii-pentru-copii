package live.vitalist.poeziipentrucopii.features.poems.domain

data class PoemHeader(
    val poemId: String,
    val title: String,
    val description: String? = null,
    val author: String? = null,
    val source: String? = null,
    val imageSha256: String? = null,
    val version: Int = 1,
    val verseCount: Int? = null,
)

data class PoemAudio(
    val voiceId: String,
    val sha256: String,
    val verseEndMs: List<Int> = emptyList(),
)

data class PoemContent(
    val poem: String,
    val backgroundImageSha256: String? = null,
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
