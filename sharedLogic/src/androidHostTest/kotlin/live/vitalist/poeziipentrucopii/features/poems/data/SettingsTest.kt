package live.vitalist.poeziipentrucopii.features.poems.data

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import live.vitalist.poeziipentrucopii.features.poems.domain.DownloadMode
import kotlin.test.*

internal class SettingsTest : PoemRepositoryFixture() {
    @Test
    fun offlineStartupRestoresPreferenceWithoutSync() = runBlocking {
        repository().setDownloadMode(DownloadMode.ONLINE_ONLY)
        connected = false
        val repo = repository()
        repo.initialize()
        assertTrue(requests.isEmpty())
        assertEquals(DownloadMode.ONLINE_ONLY, repo.downloadMode)
        assertFalse(repo.downloadStatus.value.hasError)
    }

    @Test
    fun failedSyncDoesNotShowDownloadBadge() = runBlocking {
        val repo = repository()
        repo.initialize()
        offline = true
        repo.loadHome()
        assertFalse(repo.downloadStatus.value.hasError)
        assertEquals(1, local.versions().size)
    }

    @Test
    fun manualRetryClearsFailure() = runBlocking {
        val repo = repository()
        repo.initialize()
        failuresRemaining = 2
        repo.setDownloadMode(DownloadMode.OFFLINE_FULLY)
        assertEquals(DownloadStatus(DownloadPhase.FAILED, 0, 1), repo.downloadStatus.value)
        repo.retryDownloads().join()
        assertEquals(DownloadStatus(DownloadPhase.COMPLETE, 1, 1), repo.downloadStatus.value)
    }

    @Test
    fun wifiAndStorageHaveDistinctStatuses() = runBlocking {
        val repo = repository()
        repo.initialize()
        repo.setDownloadMode(DownloadMode.OFFLINE_WIFI_ONLY)
        assertEquals(DownloadPhase.WAITING_WIFI, repo.downloadStatus.value.phase)
        wifi = true
        freeBytes = 0
        repo.retryDownloads().join()
        assertEquals(DownloadPhase.FULL, repo.downloadStatus.value.phase)
        assertTrue(repo.downloadStatus.value.hasError)
    }

    @Test
    fun clearKeepsCoverHeaderAndFavorite() = runBlocking {
        val repo = repository()
        repo.initialize()
        repo.addFavorite("p")
        repo.setDownloadMode(DownloadMode.ONLINE_ONLY)
        assertNotNull(repo.observePoemDetail("p").first())
        assertTrue(repo.clearDownloads())
        assertFalse(local.hasContent("p"))
        assertTrue(local.temporaryFiles().isEmpty())
        assertEquals(setOf("p"), local.observeFavoriteIds().first())
        assertTrue(store.contains(hash("img")))
        assertFalse(store.contains(hash("bg")))
        assertFalse(store.contains(hash("a")))
        assertEquals("p", local.versions().single().poem_key)
    }
}
