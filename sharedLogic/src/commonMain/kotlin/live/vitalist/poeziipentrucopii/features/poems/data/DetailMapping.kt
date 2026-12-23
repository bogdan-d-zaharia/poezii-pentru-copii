package live.vitalist.poeziipentrucopii.features.poems.data

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import live.vitalist.poeziipentrucopii.database.Poem_audios
import live.vitalist.poeziipentrucopii.database.Poem_contents
import live.vitalist.poeziipentrucopii.database.SelectDetail
import live.vitalist.poeziipentrucopii.features.poems.domain.PoemAudio
import live.vitalist.poeziipentrucopii.features.poems.domain.PoemContent
import live.vitalist.poeziipentrucopii.features.poems.domain.PoemDetail
import live.vitalist.poeziipentrucopii.features.poems.domain.PoemHeader

internal suspend fun PoemLocalDataSource.saveDetail(
    detail: PoemDetailDto,
    temporary: Boolean = false,
) {
    val key = detail.header.poemKey
    saveDetail(
        header = detail.header.toLocalHeader(),
        requireExisting = true,
        temporary = temporary,
        content = Poem_contents(key, detail.poem, detail.backgroundImageSha256),
        audios = detail.audios.map { audio ->
            val timestamps = audio.verseEndMs?.let { Json.encodeToString(it) }
            Poem_audios(key, audio.voiceId, audio.sha256, timestamps)
        },
    )
}

internal fun List<SelectDetail>.toDetail(): PoemDetail? {
    val row = firstOrNull() ?: return null
    val header = PoemHeader(
        poemId = row.poem_key,
        title = row.title,
        author = row.author,
        description = row.description,
        source = row.source,
        imageSha256 = row.image_sha256,
        version = row.version.toInt(),
        verseCount = row.verse_count?.toInt(),
    )
    val audios = mapNotNull { it.toAudio() }
    return PoemDetail(header, PoemContent(row.poem, row.background_image_sha256, audios))
}

private fun SelectDetail.toAudio(): PoemAudio? {
    val voice = voice_id ?: return null
    val ends = verse_end_ms?.let { Json.decodeFromString<List<Int>>(it) }.orEmpty()
    return PoemAudio(voice, checkNotNull(sha256), ends)
}
