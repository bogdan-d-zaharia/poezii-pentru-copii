package live.vitalist.poeziipentrucopii.features.poems.data

import live.vitalist.poeziipentrucopii.features.poems.domain.DownloadMode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.launch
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
    private val scope: CoroutineScope,
    private val apiClient: PoemApiClient,
    private val media: MediaCache,
    private val temporary: TemporaryStorage = TemporaryStorage(local, media.store),
    private val onWifi: () -> Boolean = { false },
    private val online: () -> Boolean = { true },
    private val readMode: suspend () -> DownloadMode = { DownloadMode.ONLINE_CACHED },
    private val writeMode: suspend (DownloadMode) -> Unit = {},
) {
    private val downloads: Downloads = Downloads(local, online, onWifi) { loadDetails(it, prefetch = true) }
    val mode = downloads.mode.asStateFlow()
    val downloadMode get() = mode.value
    val downloadStatus = downloads.status.asStateFlow()

    suspend fun initialize() {
        downloads.mode.value = readMode()
        loadHome()
    }

    suspend fun setDownloadMode(mode: DownloadMode) {
        MediaCache.writes.withLock {
            writeMode(mode)
            if (mode != DownloadMode.ONLINE_ONLY) {
                local.keepAllDetails()
                temporary.restoreReserve()
            }
            downloads.mode.value = mode
        }
        downloads.run()
    }

    fun selectMode(mode: DownloadMode) = scope.launch { setDownloadMode(mode) }

    fun retryDownloads() = scope.launch { downloads.run() }

    suspend fun clearDownloads(): Boolean {
        val result = updateMedia { local.clearDetails() }
        if (result == MediaResult.OK) downloads.status.value = DownloadStatus()
        return result == MediaResult.OK
    }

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
        if (!online()) {
            downloads.run()
            return
        }
        _syncFailed.value = updateMedia {
            val request = SyncRequest(
                sectionStore.version(),
                local.versions().associate { it.poem_key to it.version },
            )
            val response = apiClient.sync(request)
            for (header in response.poems.values) media.fetch(header.imageSha256, header.imageUrl)
            local.applySync(response, sectionStore)
        } != MediaResult.OK
        if (!_syncFailed.value) downloads.run()
    }

    fun observePoemDetail(poemId: String): Flow<PoemDetail?> = flow {
        temporary.open(poemId)
        try {
            local.observeDetail(poemId).collect { rows ->
                val saved = rows.toDetail()
                if (saved != null) {
                    emit(saved)
                    return@collect
                }
                loadDetails(poemId)
                emit(local.observeDetail(poemId).first().toDetail())
            }
        } finally {
            temporary.close(poemId)
        }
    }.distinctUntilChanged()

    private suspend fun loadDetails(poemId: String, prefetch: Boolean = false) = updateMedia {
        if (prefetch && !downloads.canPrefetch()) error("Download paused")
        if (local.hasContent(poemId)) return@updateMedia
        var temporaryOnly = downloadMode == DownloadMode.ONLINE_ONLY
        val detail = withTimeoutOrNull(media.timeoutMs) {
            val fresh = apiClient.getPoem(poemId)
            require(fresh.header.poemKey == poemId)
            try {
                media.fetchPoem(fresh, if (temporaryOnly) temporary else null)
            } catch (e: MediaStorageFull) {
                if (prefetch || temporaryOnly) throw e
                temporaryOnly = true
                media.fetchPoem(fresh, temporary)
            }
            fresh
        } ?: error("Poem download timed out")
        if (temporaryOnly) temporary.save(detail) else local.saveDetail(detail)
    }

    private suspend fun updateMedia(block: suspend () -> Unit): MediaResult = MediaCache.writes.withLock {
        try {
            block()
            MediaResult.OK
        } catch (_: MediaStorageFull) {
            MediaResult.FULL
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            MediaResult.FAILED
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
