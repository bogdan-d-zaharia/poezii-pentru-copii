package live.vitalist.poeziipentrucopii.database

import app.cash.sqldelight.async.coroutines.synchronous
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import java.sql.SQLException
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.produceIn
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import live.vitalist.poeziipentrucopii.features.poems.data.PoemLocalDataSource

class PoemLocalDataSourceTest {
    private val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
    private val db = PoeziiDatabase(driver)
    private val local = PoemLocalDataSource(db, Dispatchers.IO)
    private val header = Poem_headers("iarna", "Iarna", null, null, null, null, "ro", 1)
    private val content = Poem_contents("iarna", "Vers", null)
    private val audio = Poem_audios("iarna", "antonia", "aaa", "[1000]")

    init {
        driver.execute(null, "PRAGMA foreign_keys = ON", 0)
        PoeziiDatabase.Schema.synchronous().create(driver)
    }

    @AfterTest
    fun close() = driver.close()

    @Test
    fun headerRefreshPreservesCompletePoems() = runBlocking {
        local.saveHeaders(listOf(header))
        assertEquals(false, local.versions().single().has_content)
        local.saveDetail(header, content, emptyList())
        local.saveHeaders(listOf(header.copy(version = 2)))
        assertEquals(listOf(header), local.observeHeaders().first())
        assertEquals(true, local.versions().single().has_content)
    }

    @Test
    fun detailReplacesRecordingsAndRejectsStaleResponses() = runBlocking {
        withTimeout(5000) {
            val details = local.observeDetail("iarna").produceIn(this)
            assertTrue(details.receive().isEmpty())
            local.saveDetail(header, content, listOf(audio, audio.copy(sha256 = "bbb")))
            assertEquals(listOf("aaa", "bbb"), details.receive().map { it.sha256 })
            driver.execute(null, "INSERT INTO favorites VALUES ('iarna')", 0)
            local.saveDetail(header.copy(version = 2), content.copy(poem = "Nou"), emptyList())
            val row = details.receive().single()
            assertEquals(2L, row.version)
            assertEquals("Nou", row.poem)
            assertNull(row.sha256)
            assertFailsWith<SQLException> {
                driver.execute(null, "INSERT INTO favorites VALUES ('iarna')", 0)
            }
            details.cancel()
            local.saveDetail(header, content, listOf(audio))
            assertEquals(row, local.observeDetail("iarna").first().single())
        }
    }

    @Test
    fun duplicateRecordingRollsBackEntirePoem() = runBlocking {
        local.saveDetail(header, content, listOf(audio))
        val before = local.observeDetail("iarna").first()
        val duplicate = audio.copy(sha256 = "bbb")
        assertFailsWith<SQLException> {
            local.saveDetail(header.copy(version = 2), content.copy(poem = "Nou"), listOf(duplicate, duplicate))
        }
        assertEquals(before, local.observeDetail("iarna").first())
    }
}
