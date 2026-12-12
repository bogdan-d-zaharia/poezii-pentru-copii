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
import live.vitalist.poeziipentrucopii.features.poems.domain.PoemContent
import live.vitalist.poeziipentrucopii.features.poems.domain.PoemHeader
import live.vitalist.poeziipentrucopii.features.poems.domain.Section

class PoemRepository(
    private val fileHandler: FileHandler,
) {
    private val favoritesMutex = Mutex()
    private val _favoriteIds = MutableStateFlow<Set<String>>(emptySet())
    val favoriteIds: StateFlow<Set<String>> = _favoriteIds.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private var favoritesLoaded = false

    val sectionsOrder: List<String>
        get() = defaultPoemSectionsOrder

    fun getSection(sectionId: String): Section {
        return defaultPoemSections[sectionId] ?: Section(title = sectionId, poems = emptyList())
    }

    fun getHeader(poemId: String): PoemHeader {
        return defaultPoems[poemId]?.header
            ?: throw IllegalArgumentException("Unknown poem header: $poemId")
    }

    fun getContent(poemId: String): PoemContent {
        return defaultPoems[poemId]?.content
            ?: throw IllegalArgumentException("Unknown poem content: $poemId")
    }

    val favoriteSection: Flow<Section> = favoriteIds.map { ids ->
        Section(
            title = FAVORITES_SECTION_TITLE,
            poems = ids.mapNotNull { defaultPoems[it]?.header },
        )
    }

    val searchedPoems: Flow<List<PoemHeader>> = searchQuery.map { raw ->
        val query = raw.trim().lowercase()
        if (query.isEmpty()) return@map emptyList()
        defaultPoems.values
            .map { it.header }
            .filter { header ->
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
            val raw = fileHandler.loadJson(FAVORITES_FILE_NAME)
            _favoriteIds.value = decodeIds(raw)
            favoritesLoaded = true
        }
    }

    suspend fun addFavorite(poemId: String) = updateFavorite(poemId, add = true)

    suspend fun removeFavorite(poemId: String) = updateFavorite(poemId, add = false)

    private suspend fun updateFavorite(poemId: String, add: Boolean) {
        favoritesMutex.withLock {
            if (!favoritesLoaded) {
                val raw = fileHandler.loadJson(FAVORITES_FILE_NAME)
                _favoriteIds.value = decodeIds(raw)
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

    companion object {
        private const val FAVORITES_FILE_NAME = "favorite_poem_ids"
        private const val FAVORITES_SECTION_TITLE = "Preferate"
    }
}
