package live.vitalist.poeziipentrucopii.features.poems.data

import kotlinx.coroutines.runBlocking
import live.vitalist.poeziipentrucopii.features.poems.domain.DownloadMode
import kotlin.test.*

internal class DownloadBudgetTest : PoemRepositoryFixture() {
    @Test
    fun fullStorageStopsPrefetchWithoutRetryingOrStartingNextPoem() = runBlocking {
        val repo = repository()
        repo.loadHome()
        local.applySync(SyncResponse(poems = mapOf("q" to PoemHeaderDto("q", "Q"))), sections)
        freeBytes = 0
        repo.setDownloadMode(DownloadMode.OFFLINE_FULLY)
        assertEquals(listOf("/sync", "/poems/p"), requests.toList())
        assertFalse(local.hasContent("p"))
        assertFalse(local.hasContent("q"))
    }

    @Test
    fun backgroundAndAudioShareOneTimeoutPerAttempt() = runBlocking {
        val repo = repository()
        repo.loadHome()
        mediaDelay = 320
        repo.setDownloadMode(DownloadMode.OFFLINE_FULLY)
        assertEquals(listOf("/sync", "/poems/p", "/poems/p"), requests.toList())
        assertEquals(listOf("img", "bg", "a", "bg", "a"), downloads.toList())
        assertFalse(local.hasContent("p"))
        assertFalse(store.contains(hash("bg")))
        assertTrue(store.contains(hash("img")))
    }
}
