package live.vitalist.poeziipentrucopii.features.poems.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import live.vitalist.poeziipentrucopii.core.storage.FileHandler
import live.vitalist.poeziipentrucopii.features.poems.domain.PoemAudio
import live.vitalist.poeziipentrucopii.features.poems.domain.PoemContent
import live.vitalist.poeziipentrucopii.features.poems.domain.PoemDetail
import live.vitalist.poeziipentrucopii.features.poems.domain.PoemHeader
import live.vitalist.poeziipentrucopii.features.poems.domain.Section

class PoemRepository(
    private val fileHandler: FileHandler,
    private val apiClient: PoemApiClient = PoemApiClient(),
) {
    private val favoritesMutex = Mutex()
    private val _favoriteIds = MutableStateFlow<Set<String>>(emptySet())
    val favoriteIds: StateFlow<Set<String>> = _favoriteIds.asStateFlow()

    private val _sections = MutableStateFlow<List<Section>>(emptyList())
    val sections: StateFlow<List<Section>> = _sections.asStateFlow()

    private val _headersById = MutableStateFlow<Map<String, PoemHeader>>(emptyMap())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private var favoritesLoaded = false

    suspend fun refreshSections(lang: String? = null) {
        val loaded = apiClient.getSections(lang).map { it.toDomain() }
        _sections.value = loaded
        _headersById.value = loaded
            .flatMap { it.poems }
            .associateBy { it.poemId }
    }

    suspend fun getPoemDetail(poemId: String): PoemDetail {
        return apiClient.getPoem(poemId).toDomain()
    }

    suspend fun downloadAudio(audio: PoemAudio): ByteArray = apiClient.downloadBytes(audio.audioUrl)

    fun getHeader(poemId: String): PoemHeader {
        return _headersById.value[poemId]
            ?: throw IllegalArgumentException("Unknown poem header: $poemId")
    }

    val favoriteSection: Flow<Section> = combine(favoriteIds, _headersById) { ids, headers ->
        Section(
            sectionId = FAVORITES_SECTION_ID,
            title = FAVORITES_SECTION_TITLE,
            poems = ids.mapNotNull { headers[it] },
        )
    }

    val searchedPoems: Flow<List<PoemHeader>> = combine(searchQuery, _headersById) { raw, headers ->
        val query = raw.trim().lowercase()
        if (query.isEmpty()) return@combine emptyList()
        headers.values.filter { header ->
            header.title.lowercase().contains(query) ||
                (header.author?.lowercase()?.contains(query) == true) ||
                (header.description?.lowercase()?.contains(query) == true)
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    suspend fun loadFavorites() {
        favoritesMutex.withLock {
            if (favoritesLoaded) return
            _favoriteIds.value = decodeIds(fileHandler.loadJson(FAVORITES_FILE_NAME))
            favoritesLoaded = true
        }
    }

    suspend fun addFavorite(poemId: String) = updateFavorite(poemId, add = true)

    suspend fun removeFavorite(poemId: String) = updateFavorite(poemId, add = false)

    private suspend fun updateFavorite(poemId: String, add: Boolean) {
        favoritesMutex.withLock {
            if (!favoritesLoaded) {
                _favoriteIds.value = decodeIds(fileHandler.loadJson(FAVORITES_FILE_NAME))
                favoritesLoaded = true
            }
            val next = _favoriteIds.value.toMutableSet()
            val changed = if (add) next.add(poemId) else next.remove(poemId)
            if (!changed) return
            fileHandler.saveJson(FAVORITES_FILE_NAME, encodeIds(next))
            _favoriteIds.value = next.toSet()
        }
    }

    private fun decodeIds(raw: String?): Set<String> {
        if (raw.isNullOrBlank()) return emptySet()
        val trimmed = raw.trim()
        if (!trimmed.startsWith("[") || !trimmed.endsWith("]")) {
            throw IllegalArgumentException("Favorite poem IDs must be a JSON array of strings.")
        }
        val inner = trimmed.substring(1, trimmed.length - 1).trim()
        if (inner.isEmpty()) return emptySet()
        return inner.split(",")
            .map { it.trim().removeSurrounding("\"") }
            .filter { it.isNotEmpty() }
            .toSet()
    }

    private fun encodeIds(ids: Set<String>): String {
        return ids.joinToString(prefix = "[", postfix = "]", separator = ",") { "\"$it\"" }
    }

    private fun SectionDto.toDomain(): Section = Section(
        sectionId = sectionKey,
        title = title,
        poems = poems.map { it.toDomain() },
    )

    private fun PoemHeaderDto.toDomain(): PoemHeader = PoemHeader(
        poemId = poemKey,
        title = title,
        description = description,
        author = author,
        source = source,
        imageUrl = imageUrl,
        version = version,
    )

    private fun PoemDetailDto.toDomain(): PoemDetail = PoemDetail(
        header = header.toDomain(),
        content = PoemContent(
            poem = poem,
            backgroundImageUrl = backgroundImageUrl,
            audios = audios.map { it.toDomain() },
        ),
    )

    private fun PoemAudioDto.toDomain(): PoemAudio = PoemAudio(
        voiceId = voiceId,
        audioUrl = audioUrl,
        sha256 = sha256,
        verseEndMs = verseEndMs ?: emptyList(),
    )

    companion object {
        private const val FAVORITES_FILE_NAME = "favorite_poem_ids"
        private const val FAVORITES_SECTION_ID = "favorites"
        private const val FAVORITES_SECTION_TITLE = "Preferate"
    }
}
