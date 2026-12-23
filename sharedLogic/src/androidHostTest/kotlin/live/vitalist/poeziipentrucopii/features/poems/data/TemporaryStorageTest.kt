package live.vitalist.poeziipentrucopii.features.poems.data

import app.cash.sqldelight.async.coroutines.synchronous
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import io.ktor.utils.io.ByteReadChannel
import java.nio.file.Files
import java.security.MessageDigest
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import live.vitalist.poeziipentrucopii.database.PoeziiDatabase
import live.vitalist.poeziipentrucopii.features.sections.data.SectionLocalDataSource

class TemporaryStorageTest {
    private val dir = Files.createTempDirectory("temporary-poems").toFile()
    private val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
    private val db = PoeziiDatabase(driver)
    private val local = PoemLocalDataSource(db, Dispatchers.IO)
    private val store = AndroidMediaStore(dir, dir)
    private val cache = TemporaryStorage(local, store, 6)
    private val reserve = dir.resolve("poem-media.reserve")

    init {
        driver.execute(null, "PRAGMA foreign_keys = ON", 0)
        PoeziiDatabase.Schema.synchronous().create(driver)
    }

    @AfterTest
    fun close() {
        driver.close()
        dir.deleteRecursively()
    }

    private suspend fun poem(key: String, data: String): PoemDetailDto {
        val bytes = data.toByteArray()
        val hash = MessageDigest.getInstance("SHA-256").digest(bytes).toHexString()
        if (!store.contains(hash)) store.write(hash, ByteReadChannel(bytes))
        val header = PoemHeaderDto(key, key)
        local.applySync(SyncResponse(poems = mapOf(key to header)), SectionLocalDataSource(db, Dispatchers.IO))
        return PoemDetailDto(header, "Verse", audios = listOf(PoemAudioDto("v", "", hash, bytes.size)))
    }

    @Test
    fun evictsLeastRecentlyReadDetailsWithoutTouchingFavoritesOrPermanentData() = runBlocking {
        local.saveDetail(poem("persistent", "permanent"))
        cache.save(poem("a", "aaa"))
        cache.save(poem("b", "bbb"))
        local.addFavorite("b")
        cache.open("a")
        cache.close("a")
        TemporaryStorage(local, store, 6).save(poem("c", "ccc"))
        assertEquals(setOf("a", "c"), local.temporaryFiles().keys)
        assertFalse(local.hasContent("b"))
        assertTrue(local.hasContent("persistent"))
        assertEquals(setOf("b"), local.observeFavoriteIds().first())
        assertEquals(4, local.versions().size)
    }

    @Test
    fun countsSharedFilesOnceAndRestoresUnusedReserve() = runBlocking {
        TemporaryStorage(local, store).restoreReserve()
        assertEquals(10L * 1024 * 1024, reserve.length())
        cache.save(poem("a", "abc"))
        cache.save(poem("b", "abc"))
        cache.restoreReserve()
        assertEquals(3L, reserve.length())
        val other = poem("c", "xyz")
        cache.save(other)
        cache.restoreReserve()
        assertEquals(0L, reserve.length())
        assertEquals(3, local.temporaryFiles().size)
        val shared = local.temporaryFiles().getValue("b").single()
        cache.open("b")
        cache.close("b")
        cache.save(poem("d", "def"))
        assertFalse(store.contains(other.audios.single().sha256))
        assertFalse(local.hasContent("c"))
        assertTrue(local.hasContent("d"))
        assertFalse(local.hasContent("a"))
        assertTrue(local.hasContent("b"))
        assertTrue(store.contains(shared))
    }

    @Test
    fun evictionProtectsFilesNeededByThePendingDownload() = runBlocking {
        val old = poem("old", "abc")
        cache.save(old)
        val hash = old.audios.single().sha256
        assertTrue(cache.evictOldest(setOf(hash)))
        assertFalse(local.hasContent("old"))
        assertTrue(store.contains(hash))
        assertFalse(cache.evictOldest(emptySet()))
    }

    @Test
    fun lowSpaceDuringWriteEvictsUntilEnoughBytesAreAvailable() = runBlocking {
        cache.save(poem("a", "abc"))
        cache.save(poem("b", "abc"))
        val shared = local.temporaryFiles().getValue("a").single()
        val limited = AndroidMediaStore(dir, dir) { if (it.resolve(shared).exists()) 0L else 3L }
        val bytes = "xyz".toByteArray()
        val hash = MessageDigest.getInstance("SHA-256").digest(bytes).toHexString()
        limited.write(hash, ByteReadChannel(bytes), 6) { cache.evictOldest(setOf(hash)) }
        assertFalse(local.hasContent("a"))
        assertFalse(local.hasContent("b"))
        assertFalse(store.contains(shared))
        assertTrue(store.contains(hash))
    }

    @Test
    fun noSpaceAndNoVictimLeavesNoPartialFile() = runBlocking {
        val limited = AndroidMediaStore(dir, dir) { 0L }
        assertFailsWith<java.io.IOException> {
            limited.write("a".repeat(64), ByteReadChannel(byteArrayOf(1)), 6) { false }
        }
        assertTrue(dir.resolve("poem-media").listFiles()!!.isEmpty())
    }

    @Test
    fun rejectsOversizeAndProtectsEveryOpenReader() = runBlocking {
        cache.save(poem("a", "123456"))
        val next = poem("b", "b")
        cache.open("a")
        cache.open("a")
        cache.close("a")
        try {
            assertFailsWith<IllegalStateException> { cache.save(next) }
        } finally {
            cache.close("a")
        }
        assertFailsWith<IllegalArgumentException> { cache.save(poem("large", "1234567")) }
        assertTrue(local.hasContent("a"))
        cache.save(next)
        assertFalse(local.hasContent("a"))
    }
}
