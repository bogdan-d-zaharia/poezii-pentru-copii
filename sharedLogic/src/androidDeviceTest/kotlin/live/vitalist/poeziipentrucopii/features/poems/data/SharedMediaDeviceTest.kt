package live.vitalist.poeziipentrucopii.features.poems.data

import androidx.test.platform.app.InstrumentationRegistry
import io.ktor.utils.io.ByteReadChannel
import java.security.MessageDigest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import live.vitalist.poeziipentrucopii.database.createPoeziiDatabase
import live.vitalist.poeziipentrucopii.features.sections.data.SectionLocalDataSource
import org.junit.Assert.*
import org.junit.Test

class SharedMediaDeviceTest {
    @Test
    fun sharedBackgroundSurvivesUntilLastReferenceIsDeleted() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val dir = context.cacheDir.resolve("shared-media-test")
        val store = AndroidMediaStore(dir, dir)
        val db = createPoeziiDatabase(context)
        val local = PoemLocalDataSource(db, Dispatchers.IO)
        val sections = SectionLocalDataSource(db, Dispatchers.IO)
        val first = PoemHeaderDto("shared_first", "First")
        val second = PoemHeaderDto("shared_second", "Second")
        val bytes = "shared background".toByteArray()
        val hash = MessageDigest.getInstance("SHA-256").digest(bytes).toHexString()

        suspend fun delete(key: String) {
            local.applySync(SyncResponse(deleted = Deleted(mapOf(key to 1L))), sections)
            store.prune { local.isImageReferenced(it) || local.isAudioReferenced(it) }
        }

        try {
            local.applySync(SyncResponse(poems = mapOf(first.poemKey to first, second.poemKey to second)), sections)
            store.write(hash, ByteReadChannel(bytes))
            local.saveDetail(PoemDetailDto(first, "Verse one", backgroundImageSha256 = hash, audios = emptyList()))
            local.saveDetail(PoemDetailDto(second, "Verse two", backgroundImageSha256 = hash, audios = emptyList()))

            delete(first.poemKey)
            assertFalse(local.hasContent(first.poemKey))
            assertTrue(local.hasContent(second.poemKey))
            assertTrue(store.contains(hash))
            delete(second.poemKey)
            assertFalse(store.contains(hash))
        } finally {
            delete(first.poemKey)
            delete(second.poemKey)
            dir.deleteRecursively()
        }
    }
}
