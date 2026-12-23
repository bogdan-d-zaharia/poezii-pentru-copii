package live.vitalist.poeziipentrucopii.features.poems.data

import androidx.test.platform.app.InstrumentationRegistry
import io.ktor.utils.io.ByteReadChannel
import java.security.MessageDigest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import live.vitalist.poeziipentrucopii.database.createPoeziiDatabase
import live.vitalist.poeziipentrucopii.features.sections.data.SectionLocalDataSource
import org.junit.Test
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue

class TemporaryStorageDeviceTest {
    @Test
    fun leastRecentlyUsedDetailsAreEvictedOnAndroid() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val db = createPoeziiDatabase(context)
        val local = PoemLocalDataSource(db, Dispatchers.IO)
        val sections = SectionLocalDataSource(db, Dispatchers.IO)
        val dir = context.cacheDir
        val store = AndroidMediaStore(dir, dir)
        val cache = TemporaryStorage(local, store, 6)

        suspend fun save(key: String): String {
            val bytes = key.toByteArray()
            val hash = MessageDigest.getInstance("SHA-256").digest(bytes).toHexString()
            val header = PoemHeaderDto(key, key)
            local.applySync(SyncResponse(poems = mapOf(key to header)), sections)
            store.write(hash, ByteReadChannel(bytes))
            val audio = PoemAudioDto("v", "", hash, bytes.size)
            cache.save(PoemDetailDto(header, "Verse", audios = listOf(audio)))
            return hash
        }

        val first = save("aaa")
        val second = save("bbb")
        cache.open("aaa")
        cache.close("aaa")
        val third = save("ccc")
        assertEquals(setOf("aaa", "ccc"), local.temporaryFiles().keys)
        assertFalse(local.hasContent("bbb"))
        assertFalse(local.isAudioReferenced(second))
        assertFalse(store.contains(second))
        assertTrue(store.contains(first))
        assertTrue(store.contains(third))
        assertEquals(3, local.versions().size)
    }
}
