package live.vitalist.poeziipentrucopii.database

import app.cash.sqldelight.async.coroutines.synchronous
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.produceIn
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import live.vitalist.poeziipentrucopii.features.poems.data.PoemLocalDataSource
import live.vitalist.poeziipentrucopii.features.poems.data.PoemHeaderDto
import live.vitalist.poeziipentrucopii.features.poems.data.SyncResponse
import live.vitalist.poeziipentrucopii.features.sections.data.SectionLocalDataSource

class FavoritesTest {
    private val file = Files.createTempFile("favorites", ".db")
    private val url = "jdbc:sqlite:$file?foreign_keys=on"
    private val driver = JdbcSqliteDriver(url)
    private val db = PoeziiDatabase(driver)
    private val local = PoemLocalDataSource(db, Dispatchers.IO)
    private val sections = SectionLocalDataSource(db, Dispatchers.IO)

    private val poem = PoemHeaderDto("iarna", "Iarna")

    private suspend fun save(header: PoemHeaderDto) =
        local.applySync(SyncResponse(poems = mapOf("iarna" to header)), sections)

    init {
        PoeziiDatabase.Schema.synchronous().create(driver)
    }

    @AfterTest
    fun close() {
        driver.close()
        Files.deleteIfExists(file)
    }

    @Test
    fun favoriteSurvivesHeaderUpdateAndReopeningDatabase() = runBlocking {
        save(poem)
        local.addFavorite("iarna")
        val updated = poem.copy(title = "Titlu nou", version = 2)
        save(updated)
        driver.close()
        JdbcSqliteDriver(url).use { reopened ->
            val source = PoemLocalDataSource(PoeziiDatabase(reopened), Dispatchers.IO)
            assertEquals(setOf("iarna"), source.observeFavoriteIds().first())
        }
    }

    @Test
    fun observesAddAndRemoveWithoutDuplicates() = runBlocking {
        save(poem)
        withTimeout(5000) {
            val ids = local.observeFavoriteIds().produceIn(this)
            assertTrue(ids.receive().isEmpty())
            local.addFavorite("iarna")
            assertEquals(setOf("iarna"), ids.receive())
            local.removeFavorite("iarna")
            assertTrue(ids.receive().isEmpty())
            ids.cancel()
            local.removeFavorite("iarna")
            assertTrue(local.observeFavoriteIds().first().isEmpty())
            local.addFavorite("iarna")
            local.addFavorite("iarna")
            assertEquals(setOf("iarna"), local.observeFavoriteIds().first())
        }
    }
}
