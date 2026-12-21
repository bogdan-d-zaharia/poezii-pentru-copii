package live.vitalist.poeziipentrucopii.features.sections.domain

internal data class Section(
    val sectionKey: String,
    val title: String,
    val poemKeys: List<String>,
)
