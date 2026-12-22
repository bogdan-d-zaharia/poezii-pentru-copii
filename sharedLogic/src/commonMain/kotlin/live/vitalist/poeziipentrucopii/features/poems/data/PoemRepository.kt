package live.vitalist.poeziipentrucopii.features.poems.data

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import live.vitalist.poeziipentrucopii.features.sections.data.SectionLocalDataSource
import live.vitalist.poeziipentrucopii.features.sections.domain.Section as SectionKeys
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.onStart
import live.vitalist.poeziipentrucopii.features.poems.domain.PoemDetail
import live.vitalist.poeziipentrucopii.features.poems.domain.PoemHeader
import live.vitalist.poeziipentrucopii.features.poems.domain.Section

class PoemRepository internal constructor(
    private val local: PoemLocalDataSource,
    private val sectionStore: SectionLocalDataSource,
    scope: CoroutineScope,
    private val apiClient: PoemApiClient = PoemApiClient(),
) {
    val favoriteIds = local.observeFavoriteIds()
        .stateIn(scope, SharingStarted.Eagerly, emptySet())

    private val headersById = local.observeHeaders().map { rows ->
        rows.associate { it.poem_key to it.toDomain() }
    }.stateIn(scope, SharingStarted.Eagerly, emptyMap())

    val sections = combine(sectionStore.observeSections(), headersById) { rows, headers ->
        rows.groupBy { it.section_key }.map { (key, members) ->
            Section(key, members.first().title, members.mapNotNull { headers[it.poem_key] })
        }
    }.stateIn(scope, SharingStarted.Eagerly, emptyList())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    suspend fun loadHome() = coroutineScope {
        val sections = async { apiClient.getSections() }
        local.saveHeaders(apiClient.getPoems().map { it.toLocalHeader() })
        val snapshot = sections.await()
        sectionStore.replaceSections(snapshot.version, snapshot.sections.map {
            SectionKeys(it.sectionKey, it.title, it.poemKeys)
        })
    }

    fun observePoemDetail(poemId: String): Flow<PoemDetail?> = local.observeDetail(poemId)
        .map { it.toDetail() }
        .onStart { loadDetailIfMissing(poemId) }

    private suspend fun loadDetailIfMissing(poemId: String) {
        if (local.hasContent(poemId)) return
        val fresh = try {
            apiClient.getPoem(poemId)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            return
        }
        if (fresh.header.poemKey == poemId) local.saveDetail(fresh)
    }

    val favoriteSection: Flow<Section> = combine(favoriteIds, headersById) { ids, headers ->
        Section(
            sectionId = FAVORITES_SECTION_ID,
            title = FAVORITES_SECTION_TITLE,
            poems = ids.mapNotNull { headers[it] },
        )
    }

    val searchedPoems: Flow<List<PoemHeader>> = combine(searchQuery, headersById) { raw, headers ->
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

    suspend fun addFavorite(poemId: String) = local.addFavorite(poemId)

    suspend fun removeFavorite(poemId: String) = local.removeFavorite(poemId)

    companion object {
        private const val FAVORITES_SECTION_ID = "favorites"
        private const val FAVORITES_SECTION_TITLE = "Preferate"
    }
}
