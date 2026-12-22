package live.vitalist.poeziipentrucopii.features.poems.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PoemHeaderDto(
    @SerialName("poem_key") val poemKey: String,
    val title: String,
    val description: String? = null,
    val author: String? = null,
    val source: String? = null,
    @SerialName("image_url") val imageUrl: String? = null,
    @SerialName("image_sha256") val imageSha256: String? = null,
    val language: String = "ro",
    val version: Int = 1,
    @SerialName("verse_count") val verseCount: Int? = null,
)

@Serializable
data class SectionsDto(val version: Long, val sections: List<SectionDto>)

@Serializable
data class SectionDto(
    @SerialName("section_key") val sectionKey: String,
    val title: String,
    @SerialName("poem_keys") val poemKeys: List<String>,
)

@Serializable
data class PoemAudioDto(
    @SerialName("voice_id") val voiceId: String,
    @SerialName("audio_url") val audioUrl: String,
    val sha256: String,
    @SerialName("size_bytes") val sizeBytes: Int,
    @SerialName("verse_end_ms") val verseEndMs: List<Int>? = null,
)

@Serializable
data class PoemDetailDto(
    val header: PoemHeaderDto,
    val poem: String,
    @SerialName("background_image_url") val backgroundImageUrl: String? = null,
    @SerialName("background_image_sha256") val backgroundImageSha256: String? = null,
    val audios: List<PoemAudioDto>,
)

@Serializable
internal data class SyncRequest(
    @SerialName("sections_version") val sectionsVersion: Long?,
    @SerialName("poem_versions") val poemVersions: Map<String, Long>,
)

@Serializable
internal data class SyncResponse(
    val sections: SectionsDto? = null,
    val poems: Map<String, PoemHeaderDto> = emptyMap(),
    val deleted: Deleted? = null,
)

@Serializable
internal data class Deleted(val poems: Map<String, Long>)
