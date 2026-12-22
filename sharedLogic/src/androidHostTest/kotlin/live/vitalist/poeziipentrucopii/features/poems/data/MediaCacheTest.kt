package live.vitalist.poeziipentrucopii.features.poems.data

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.utils.io.ByteReadChannel
import java.nio.file.Files
import java.security.MessageDigest
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.runBlocking

class MediaCacheTest {
    private val dir = Files.createTempDirectory("media").toFile()
    private val store = AndroidMediaStore(dir, dir)
    private val bytes = ByteArray(100_000) { it.toByte() }
    private val hash = MessageDigest.getInstance("SHA-256").digest(bytes).toHexString()

    @AfterTest
    fun close() {
        dir.deleteRecursively()
    }

    @Test
    fun retriesFromScratchAndReusesVerifiedBytes() = runBlocking {
        var requests = 0
        HttpClient(MockEngine {
            requests++
            respond(if (requests == 1) bytes.copyOf(12) else bytes)
        }).use { client ->
            val cache = MediaCache(store, PoemApiClient("https://test", client))
            cache.fetch(hash, "https://test/one")
            cache.fetch(hash, "https://test/two")
            assertEquals(2, requests)
            val file = dir.walk().single { it.isFile }
            assertEquals(hash, file.name)
            assertTrue(file.readBytes().contentEquals(bytes))
        }
    }

    @Test
    fun onlyRemovesUnreferencedFilesAndTheirPcm() = runBlocking {
        store.write(hash, ByteReadChannel(bytes))
        val pcm = dir.resolve("$hash.f32").apply { writeBytes(bytes) }
        dir.resolve("poem-media/abandoned.part").writeBytes(bytes)
        store.prune { it == hash }
        assertTrue(store.contains(hash))
        assertTrue(pcm.exists())
        assertFalse(dir.walk().any { it.extension == "part" })
        store.prune { false }
        assertFalse(store.contains(hash))
        assertFalse(pcm.exists())
    }

    @Test
    fun rejectsInvalidHashesAndNeverPublishesPartialBytes() = runBlocking {
        assertFailsWith<IllegalArgumentException> { store.write("../bad", ByteReadChannel(bytes)) }
        assertFailsWith<IllegalStateException> { store.write(hash, ByteReadChannel(bytes.copyOf(32))) }
        assertFalse(dir.walk().any { it.isFile })
    }
}
