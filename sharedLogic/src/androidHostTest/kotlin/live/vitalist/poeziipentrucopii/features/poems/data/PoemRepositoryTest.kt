package live.vitalist.poeziipentrucopii.features.poems.data

import app.cash.sqldelight.async.coroutines.synchronous
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.HttpHeaders
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import live.vitalist.poeziipentrucopii.features.sections.data.SectionLocalDataSource
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import live.vitalist.poeziipentrucopii.database.PoeziiDatabase

class PoemRepositoryTest {
    private val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
    private val db = PoeziiDatabase(driver)
    private val sections = SectionLocalDataSource(db, Dispatchers.IO)
    private val local = PoemLocalDataSource(db, Dispatchers.IO)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private fun hash(text: String) = java.security.MessageDigest.getInstance("SHA-256")
        .digest(text.toByteArray()).toHexString()
    private val header = """{"poem_key":"p","title":"Titlu","verse_count":1,"image_url":"https://media/img","image_sha256":"${hash("img")}"}"""
    private val requests = java.util.concurrent.CopyOnWriteArrayList<String>()
    private var offline = false
    private var corrupt: String? = null
    private var extraRecording = ""
    private val downloads = java.util.concurrent.CopyOnWriteArrayList<String>()
    private fun versionsAreCurrent(request: io.ktor.client.request.HttpRequestData): Boolean {
        val body = request.body as io.ktor.http.content.TextContent
        val versions = kotlinx.serialization.json.Json.decodeFromString<SyncRequest>(body.text)
        return versions.poemVersions == mapOf("p" to 1L) && versions.sectionsVersion == 1L
    }

    private val client = HttpClient(MockEngine { request ->
        if (request.url.host == "media") {
            check(!offline)
            val name = request.url.encodedPath.removePrefix("/")
            downloads.add(name)
            return@MockEngine respond(if (name == corrupt) "corrupt" else name)
        }
        requests.add(request.url.encodedPath)
        if (offline) error("Offline")
        val body = when (request.url.encodedPath) {
            "/sync" -> if (versionsAreCurrent(request)) "{}" else """{"sections":{"version":1,"sections":[{"section_key":"s","title":"Test","poem_keys":["p"]}]},
                "poems":{"p":$header}}"""
            "/poems/p" -> """{"header":$header,"poem":"Vers","background_image_url":"https://media/bg","background_image_sha256":"${hash("bg")}",
                "audios":[{"voice_id":"v","audio_url":"https://media/a","sha256":"${hash("a")}",
                "size_bytes":3,"verse_end_ms":[1200]}$extraRecording]}"""
            else -> error("Unexpected request")
        }
        respond(body, headers = headersOf(HttpHeaders.ContentType, "application/json"))
    }) { install(ContentNegotiation) { json() } }
    init {
        driver.execute(null, "PRAGMA foreign_keys = ON", 0)
        PoeziiDatabase.Schema.synchronous().create(driver)
    }

    private val api = PoemApiClient("https://test", client)
    private val files = java.nio.file.Files.createTempDirectory("poem-media-test").toFile()
    private val store = AndroidMediaStore(files, files)
    private fun repository() = PoemRepository(local, sections, scope, api, MediaCache(store, api, 500))

    @AfterTest
    fun close() {
        runBlocking { scope.coroutineContext.job.cancelAndJoin() }
        files.deleteRecursively()
        client.close()
        driver.close()
    }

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
        assertTrue(files.walk().none { it.isFile })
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
