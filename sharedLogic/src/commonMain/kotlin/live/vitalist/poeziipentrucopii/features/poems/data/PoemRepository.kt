package live.vitalist.poeziipentrucopii.features.poems.data

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import live.vitalist.poeziipentrucopii.features.sections.data.SectionLocalDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.sync.withLock
import live.vitalist.poeziipentrucopii.features.poems.domain.PoemDetail
import live.vitalist.poeziipentrucopii.features.poems.domain.PoemHeader
import live.vitalist.poeziipentrucopii.features.poems.domain.Section

class PoemRepository internal constructor(
    private val local: PoemLocalDataSource,
    private val sectionStore: SectionLocalDataSource,
    scope: CoroutineScope,
    private val apiClient: PoemApiClient,
    private val media: MediaCache,
    private val temporary: TemporaryStorage = TemporaryStorage(local, media.store),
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

    private val _syncFailed = MutableStateFlow(false)
    val syncFailed = _syncFailed.asStateFlow()

    suspend fun loadHome() {
        _syncFailed.value = !updateMedia {
            val request = SyncRequest(
                sectionStore.version(),
                local.versions().associate { it.poem_key to it.version },
            )
            val response = apiClient.sync(request)
            for (header in response.poems.values) media.fetch(header.imageSha256, header.imageUrl)
            local.applySync(response, sectionStore)
        }
    }

    fun observePoemDetail(poemId: String): Flow<PoemDetail?> =
        observePoemDetail(poemId, temporaryOnly = false)

    internal fun observePoemDetail(poemId: String, temporaryOnly: Boolean): Flow<PoemDetail?> = flow {
        temporary.open(poemId)
        try {
            local.observeDetail(poemId).collect { rows ->
                val saved = rows.toDetail()
                if (saved != null) {
                    emit(saved)
                    return@collect
                }
                loadDetails(poemId, temporaryOnly)
                emit(local.observeDetail(poemId).first().toDetail())
            }
        } finally {
            temporary.close(poemId)
        }
    }.distinctUntilChanged()

    private suspend fun loadDetails(poemId: String, temporaryOnly: Boolean) = updateMedia {
        if (local.hasContent(poemId)) return@updateMedia
        val fresh = apiClient.getPoem(poemId)
        require(fresh.header.poemKey == poemId)
        media.fetchPoem(fresh, if (temporaryOnly) temporary else null)
        if (temporaryOnly) temporary.save(fresh) else local.saveDetail(fresh)
    }

    private suspend fun updateMedia(block: suspend () -> Unit): Boolean = MediaCache.writes.withLock {
        try {
            block()
            true
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            false
        } finally {
            media.store.prune { local.isImageReferenced(it) || local.isAudioReferenced(it) }
            temporary.restoreReserve()
        }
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
