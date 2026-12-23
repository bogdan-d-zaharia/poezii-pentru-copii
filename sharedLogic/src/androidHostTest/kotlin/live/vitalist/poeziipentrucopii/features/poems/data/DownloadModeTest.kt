package live.vitalist.poeziipentrucopii.features.poems.data

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import live.vitalist.poeziipentrucopii.features.poems.domain.DownloadMode
import kotlin.test.*

internal class DownloadModeTest : PoemRepositoryFixture() {
    @Test
    fun failedPoemIsRetriedAfterOtherDownloads() = runBlocking {
        val repo = repository()
        repo.loadHome()
        local.applySync(SyncResponse(poems = mapOf("q" to PoemHeaderDto("q", "Q"))), sections)
        failuresRemaining = 1
        repo.setDownloadMode(DownloadMode.OFFLINE_FULLY)
        assertEquals(listOf("/sync", "/poems/p", "/poems/q", "/poems/p"), requests.toList())
        assertTrue(local.hasContent("q"))
        assertTrue(local.hasContent("p"))
    }

    @Test
    fun persistentFailureDoesNotLoop() = runBlocking {
        val repo = repository()
        repo.loadHome()
        failuresRemaining = 3
        repo.setDownloadMode(DownloadMode.OFFLINE_FULLY)
        assertEquals(2, requests.count { it == "/poems/p" })
        assertFalse(local.hasContent("p"))
    }

    @Test
    fun cachedByDefaultAndSwitchingToOnlineOnlyKeepsSavedDetails() = runBlocking {
        val repo = repository()
        repo.loadHome()
        assertEquals(DownloadMode.ONLINE_CACHED, repo.downloadMode)
        assertFalse(local.hasContent("p"))
        assertNotNull(repo.observePoemDetail("p").first())
        repo.setDownloadMode(DownloadMode.ONLINE_ONLY)
        assertTrue(local.hasContent("p"))
        assertTrue(local.temporaryFiles().isEmpty())
    }

    @Test
    fun wifiOnlyWaitsUntilSyncOnWifi() = runBlocking {
        val repo = repository()
        repo.setDownloadMode(DownloadMode.OFFLINE_WIFI_ONLY)
        repo.loadHome()
        assertFalse(local.hasContent("p"))
        wifi = true
        repo.loadHome()
        assertTrue(local.hasContent("p"))
        assertTrue(local.temporaryFiles().isEmpty())
    }

    @Test
    fun fullyOfflinePrefetchesWithoutWifi() = runBlocking {
        val repo = repository()
        repo.loadHome()
        repo.setDownloadMode(DownloadMode.OFFLINE_FULLY)
        assertTrue(local.hasContent("p"))
    }

    @Test
    fun offlineModeKeepsTemporaryDetailsWithoutDownloadingAgain() =
        verifyPromotion(DownloadMode.OFFLINE_FULLY)

    @Test
    fun cachedModeKeepsTemporaryDetailsWithoutDownloadingAgain() =
        verifyPromotion(DownloadMode.ONLINE_CACHED)

    @Test
    fun wifiOnlyKeepsTemporaryDetailsEvenWithoutWifi() =
        verifyPromotion(DownloadMode.OFFLINE_WIFI_ONLY)

    private fun verifyPromotion(mode: DownloadMode) = runBlocking {
        val repo = repository()
        repo.setDownloadMode(DownloadMode.ONLINE_ONLY)
        repo.loadHome()
        assertNotNull(repo.observePoemDetail("p").first())
        assertTrue("p" in local.temporaryFiles())
        val before = requests.toList()
        repo.setDownloadMode(mode)
        assertTrue(local.hasContent("p"))
        assertTrue(local.temporaryFiles().isEmpty())
        assertEquals(before, requests.toList())
    }

    @Test
    fun lowSpaceUsesReserveWithoutChangingPreference() = runBlocking {
        val repo = repository()
        repo.loadHome()
        freeBytes = 0
        assertNotNull(repo.observePoemDetail("p").first())
        assertEquals(setOf("p"), local.temporaryFiles().keys)
        assertEquals(DownloadMode.ONLINE_CACHED, repo.downloadMode)
    }
}
