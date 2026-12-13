package live.vitalist.poeziipentrucopii.features.poems.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PoemHeaderDto(
    @SerialName("poem_key") val poemKey: String,
    @SerialName("section_key") val sectionKey: String? = null,
    val title: String,
    val description: String? = null,
    val author: String? = null,
    val source: String? = null,
    @SerialName("image_url") val imageUrl: String? = null,
    val language: String = "ro",
    val version: Int = 1,
)

@Serializable
data class SectionDto(
    @SerialName("section_key") val sectionKey: String,
    val title: String,
    @SerialName("order_index") val orderIndex: Int,
    val poems: List<PoemHeaderDto>,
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
    val audios: List<PoemAudioDto>,
)

@Serializable
data class PoemSyncItemDto(
    @SerialName("poem_key") val poemKey: String,
    val version: Int,
)
