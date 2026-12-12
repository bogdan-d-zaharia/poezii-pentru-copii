package live.vitalist.poeziipentrucopii.features.poems.domain

data class PoemHeader(
    val poemId: String,
    val title: String,
    val description: String? = null,
    val author: String? = null,
    val source: String? = null,
    val image: String? = null,
)

data class PoemContent(
    val poem: String,
)

data class Section(
    val title: String,
    val poems: List<PoemHeader>,
)
