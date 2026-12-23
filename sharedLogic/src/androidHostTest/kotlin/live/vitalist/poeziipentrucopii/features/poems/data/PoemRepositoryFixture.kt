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
import kotlinx.coroutines.*
import live.vitalist.poeziipentrucopii.database.PoeziiDatabase

internal abstract class PoemRepositoryFixture {
    private val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
    private val db = PoeziiDatabase(driver)
    protected val sections = SectionLocalDataSource(db, Dispatchers.IO)
    protected val local = PoemLocalDataSource(db, Dispatchers.IO)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    protected fun hash(text: String) = java.security.MessageDigest.getInstance("SHA-256")
        .digest(text.toByteArray()).toHexString()
    private val header = """{"poem_key":"p","title":"Titlu","verse_count":1,"image_url":"https://media/img","image_sha256":"${hash("img")}"}"""
    protected val requests = java.util.concurrent.CopyOnWriteArrayList<String>()
    protected var offline = false
    protected var mediaDelay = 0L
    protected var failuresRemaining = 0
    protected var corrupt: String? = null
    protected var extraRecording = ""
    protected val downloads = java.util.concurrent.CopyOnWriteArrayList<String>()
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
            delay(mediaDelay)
            return@MockEngine respond(if (name == corrupt) "corrupt" else name)
        }
        requests.add(request.url.encodedPath)
        if (offline) error("Offline")
        if (request.url.encodedPath == "/poems/p" && failuresRemaining > 0) {
            failuresRemaining--
            error("Download failed")
        }
        val body = when (request.url.encodedPath) {
            "/poems/q" -> """{"header":{"poem_key":"q","title":"Q"},"poem":"Vers","audios":[]}"""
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
    protected val files = java.nio.file.Files.createTempDirectory("poem-media-test").toFile()
    protected var connected = true
    private var preference = live.vitalist.poeziipentrucopii.features.poems.domain.DownloadMode.ONLINE_CACHED
    protected var wifi = false
    protected var freeBytes: Long? = null
    protected val store = AndroidMediaStore(files, files) { freeBytes?.plus(64L - files.resolve("poem-media.reserve").length()) ?: it.usableSpace }
    protected fun repository(capacity: Long = 64) = PoemRepository(
        local, sections, scope, api, MediaCache(store, api, 500),
        TemporaryStorage(local, store, capacity), onWifi = { wifi },
        online = { connected }, readMode = { preference }, writeMode = { preference = it },
    )

    @AfterTest
    fun close() {
        runBlocking { scope.coroutineContext.job.cancelAndJoin() }
        files.deleteRecursively()
        client.close()
        driver.close()
    }

}
