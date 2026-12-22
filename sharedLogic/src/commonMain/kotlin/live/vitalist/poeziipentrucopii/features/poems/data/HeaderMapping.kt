package live.vitalist.poeziipentrucopii.features.poems.data

import live.vitalist.poeziipentrucopii.database.Poem_headers
import live.vitalist.poeziipentrucopii.features.poems.domain.PoemHeader

internal fun PoemHeaderDto.toLocalHeader() = Poem_headers(
    poemKey, title, description, author, source, imageSha256, language, version.toLong(), verseCount?.toLong(),
)

internal fun Poem_headers.toDomain() = PoemHeader(
    poem_key, title, description, author, source, image_sha256, version.toInt(), verse_count?.toInt(),
)
