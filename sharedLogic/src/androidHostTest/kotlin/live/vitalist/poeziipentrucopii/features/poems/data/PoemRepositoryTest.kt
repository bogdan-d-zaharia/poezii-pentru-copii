package live.vitalist.poeziipentrucopii.features.poems.data

import live.vitalist.poeziipentrucopii.features.poems.domain.DownloadMode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.test.assertFalse
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

internal class PoemRepositoryTest : PoemRepositoryFixture() {
    @Test
    fun homeRestoresFromSQLiteWithoutSignedUrls() = runBlocking {
        withTimeout(5000) {
            val repo = repository()
            repo.loadHome()
            repo.sections.first { it.firstOrNull()?.poems?.firstOrNull()?.imageSha256 == hash("img") }
            assertEquals(hash("img"), local.observeHeaders().first().single().image_sha256)
            repo.addFavorite("p")
            val restored = repository()
            assertEquals(listOf("/sync"), requests.sorted())
            restored.sections.first { it.singleOrNull()?.poems?.singleOrNull()?.poemId == "p" }
            requests.clear()
            restored.loadHome()
            assertEquals(listOf("/sync"), requests.sorted())
            val poem = restored.favoriteSection.first { it.poems.isNotEmpty() }.poems.single()
            assertEquals("Titlu", poem.title)
            assertEquals(1, poem.verseCount)
            assertEquals(hash("img"), poem.imageSha256)
        }
    }

    @Test
    fun downloadsDetailsOnlyOnceAndObservesLocalChanges() = runBlocking {
        withTimeout(5000) {
            val repo = repository()
            repo.loadHome()
            val detail = checkNotNull(repo.observePoemDetail("p").first())
            val details = repo.observePoemDetail("p").produceIn(this)
            assertEquals(detail, details.receive())
            assertEquals(listOf("/poems/p", "/sync"), requests.sorted())
            val audio = detail.content.audios.single()
            assertEquals(listOf(1200), audio.verseEndMs)
            assertEquals("v", audio.voiceId)
            assertEquals(hash("a"), audio.sha256)
            assertEquals(hash("img"), detail.header.imageSha256)
            assertEquals(hash("bg"), detail.content.backgroundImageSha256)
            assertEquals(hash("bg"), local.observeDetail("p").first().single().background_image_sha256)
            val updated = PoemHeaderDto("p", "Titlu", version = 2)
            local.saveDetail(PoemDetailDto(updated, "Nou", audios = emptyList()))
            assertEquals("Nou", details.receive()?.content?.poem)
            details.cancel()
        }
    }

    @Test
    fun temporaryDownloadReservesOnlyUnusedSpaceAndKeepsCoverPermanent() = runBlocking {
        val repo = repository()
        repo.loadHome()
        repo.setDownloadMode(DownloadMode.ONLINE_ONLY)
        val reserve = files.resolve("poem-media.reserve")
        assertEquals(64L, reserve.length())
        checkNotNull(repo.observePoemDetail("p").first())
        assertEquals(setOf(hash("bg"), hash("a")), local.temporaryFiles().getValue("p").toSet())
        assertEquals(61L, reserve.length())
    }

    @Test
    fun oversizedDownloadKeepsHeaderAndReleasesStagedFiles() = runBlocking {
        val repo = repository(capacity = 2)
        repo.setDownloadMode(DownloadMode.ONLINE_ONLY)
        repo.loadHome()
        assertNull(repo.observePoemDetail("p").first())
        assertFalse(local.hasContent("p"))
        assertTrue(store.contains(hash("img")))
        assertFalse(store.contains(hash("bg")))
        assertEquals(2L, files.resolve("poem-media.reserve").length())
    }

    @Test
    fun unchangedVersionsDoNotDownloadMediaAgain() = runBlocking {
        val repo = repository()
        repo.loadHome()
        assertEquals(listOf("img"), downloads.toList())
        downloads.clear()
        repo.loadHome()
        assertTrue(downloads.isEmpty())
        assertTrue(!repo.syncFailed.value)
    }

    @Test
    fun failedCoverDoesNotPublishHeaderOrSections() = runBlocking {
        corrupt = "img"
        val repo = repository()
        repo.loadHome()
        assertTrue(repo.syncFailed.value)
        assertTrue(local.observeHeaders().first().isEmpty())
        assertNull(sections.version())
        assertTrue(downloads.size >= 2)
        assertTrue(files.resolve("poem-media").walk().none { it.isFile })
    }

    @Test
    fun audioFailureRollsBackAllDetailsAndReopenRetriesTheWholeBlock() = runBlocking {
        val repo = repository()
        repo.loadHome()
        repo.addFavorite("p")
        extraRecording = """,{"voice_id":"v","audio_url":"https://media/b","sha256":"${hash("b")}","size_bytes":1}"""
        corrupt = "b"
        assertNull(repo.observePoemDetail("p").first())
        assertTrue(local.observeDetail("p").first().isEmpty())
        assertTrue(!local.hasContent("p"))
        assertTrue(!store.contains(hash("a")))
        assertTrue(!store.contains(hash("b")))
        assertTrue(!store.contains(hash("bg")))
        assertTrue(store.contains(hash("img")))
        assertEquals(setOf("p"), local.observeFavoriteIds().first())
        corrupt = null
        downloads.clear()
        val full = checkNotNull(repo.observePoemDetail("p").first())
        assertEquals(2, full.content.audios.size)
        assertEquals(listOf("bg", "a", "b"), downloads.toList())
        offline = true
        requests.clear()
        assertEquals(full, repository().observePoemDetail("p").first())
        assertTrue(requests.isEmpty())
    }

    @Test
    fun offlineShowsSavedPoemAndReportsMissingDetail() = runBlocking {
        withTimeout(5000) {
            val repo = repository()
            repo.loadHome()
            requests.clear()
            offline = true
            repo.loadHome()
            repo.setSearchQuery("TITLU")
            val match = repo.searchedPoems.first { it.isNotEmpty() }.single()
            assertEquals("p", match.poemId)
            assertEquals(listOf("/sync"), requests.toList())
            assertNull(repo.observePoemDetail("p").first())
            local.saveDetail(PoemDetailDto(PoemHeaderDto("p", "Titlu"), "Salvat", audios = emptyList()))
            assertEquals("Salvat", repo.observePoemDetail("p").first()?.content?.poem)
            assertEquals(listOf("/poems/p", "/sync"), requests.sorted())
        }
    }
}
