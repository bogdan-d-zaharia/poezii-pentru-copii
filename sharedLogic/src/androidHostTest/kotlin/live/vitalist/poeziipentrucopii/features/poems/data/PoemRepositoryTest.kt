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
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import live.vitalist.poeziipentrucopii.database.PoeziiDatabase

class PoemRepositoryTest {
    private val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
    private val db = PoeziiDatabase(driver)
    private val sections = SectionLocalDataSource(db, Dispatchers.IO)
    private val local = PoemLocalDataSource(db, Dispatchers.IO)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val header = """{"poem_key":"p","title":"Titlu","verse_count":1,"image_url":"cover","image_sha256":"img"}"""
    private val requests = java.util.concurrent.CopyOnWriteArrayList<String>()
    private var offline = false
    private val client = HttpClient(MockEngine { request ->
        requests.add(request.url.encodedPath)
        if (offline) error("Offline")
        val body = when (request.url.encodedPath) {
            "/sync" -> """{"sections":{"version":1,"sections":[{"section_key":"s","title":"Test","poem_keys":["p"]}]},
                "poems":{"p":$header}}"""
            "/poems/p" -> """{"header":$header,"poem":"Vers","background_image_sha256":"bg",
                "audios":[{"voice_id":"v","audio_url":"https://test/audio","sha256":"a",
                "size_bytes":3,"verse_end_ms":[1200]}]}"""
            else -> error("Unexpected request")
        }
        respond(body, headers = headersOf(HttpHeaders.ContentType, "application/json"))
    }) { install(ContentNegotiation) { json() } }
    init {
        driver.execute(null, "PRAGMA foreign_keys = ON", 0)
        PoeziiDatabase.Schema.synchronous().create(driver)
    }

    private fun repository() = PoemRepository(local, sections, scope, PoemApiClient("https://test", client))

    @AfterTest
    fun close() {
        runBlocking { scope.coroutineContext.job.cancelAndJoin() }
        client.close()
        driver.close()
    }

    @Test
    fun homeRestoresFromSQLiteWithoutSignedUrls() = runBlocking {
        withTimeout(5000) {
            val repo = repository()
            repo.loadHome()
            repo.sections.first { it.firstOrNull()?.poems?.firstOrNull()?.imageSha256 == "img" }
            assertEquals("img", local.observeHeaders().first().single().image_sha256)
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
            assertEquals("img", poem.imageSha256)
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
            assertEquals("a", audio.sha256)
            assertEquals("img", detail.header.imageSha256)
            assertEquals("bg", detail.content.backgroundImageSha256)
            assertEquals("bg", local.observeDetail("p").first().single().background_image_sha256)
            val updated = PoemHeaderDto("p", "Titlu", version = 2)
            local.saveDetail(PoemDetailDto(updated, "Nou", audios = emptyList()))
            assertEquals("Nou", details.receive()?.content?.poem)
            details.cancel()
        }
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
