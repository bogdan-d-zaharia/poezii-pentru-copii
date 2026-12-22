package live.vitalist.poeziipentrucopii.database

import app.cash.sqldelight.async.coroutines.synchronous
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import live.vitalist.poeziipentrucopii.features.poems.data.PoemLocalDataSource

class MediaReferencesTest {
    private val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
    private val db = PoeziiDatabase(driver)
    private val local = PoemLocalDataSource(db, Dispatchers.IO)

    init {
        driver.execute(null, "PRAGMA foreign_keys = ON", 0)
        PoeziiDatabase.Schema.synchronous().create(driver)
    }

    @AfterTest
    fun close() = driver.close()

    @Test
    fun sharedImageRemainsReferencedByBackgroundAfterCoverRemoval() = runBlocking {
        savePoem("iarna", cover = "shared")
        assertTrue(local.isImageReferenced("shared"))
        savePoem("vara", background = "shared")
        savePoem("iarna", version = 2)
        assertTrue(local.isImageReferenced("shared"))
        assertFalse(local.isAudioReferenced("shared"))
        savePoem("vara", version = 2)
        assertFalse(local.isImageReferenced("shared"))
    }

    @Test
    fun sharedAudioRemainsReferencedUntilLastRecordingIsRemoved() = runBlocking {
        savePoem("iarna", audio = "shared")
        savePoem("vara", audio = "shared")
        savePoem("iarna", version = 2)
        assertTrue(local.isAudioReferenced("shared"))
        assertFalse(local.isImageReferenced("shared"))
        savePoem("vara", version = 2)
        assertFalse(local.isAudioReferenced("shared"))
    }

    private suspend fun savePoem(
        key: String,
        cover: String? = null,
        background: String? = null,
        audio: String? = null,
        version: Long = 1,
    ) {
        local.saveDetail(
            Poem_headers(key, key, null, null, null, cover, "ro", version, 1),
            Poem_contents(key, "Vers", background),
            listOfNotNull(audio?.let { Poem_audios(key, "antonia", it, null) }),
        )
    }
}
