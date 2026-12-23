package live.vitalist.poeziipentrucopii.features.poems.data

import androidx.test.platform.app.InstrumentationRegistry
import io.ktor.utils.io.ByteReadChannel
import java.io.File
import java.io.IOException
import java.security.MessageDigest
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test

class PhysicalStorageDeviceTest {
    @Test
    fun diskPressureConsumesReserveAndEvictsUntilWriteFits() = runBlocking {
        assumeTrue(InstrumentationRegistry.getArguments().getString("physicalStorage") == "true")
        val dir = InstrumentationRegistry.getInstrumentation().targetContext
            .noBackupFilesDir.resolve("physical-storage-test")
        check(dir.mkdirs())
        val store = AndroidMediaStore(dir, dir)
        val filler = dir.resolve("filler")
        val extra = dir.resolve("extra")
        val victim = dir.resolve("victim")
        val reserve = dir.resolve("poem-media.reserve")
        val budget = 10L * 1024 * 1024
        try {
            store.reserve(budget)
            assertEquals(budget, reserve.length())
            allocate(victim, 256 * 1024L)
            val bytes = ByteArray(128 * 1024) { 1 }
            val hash = MessageDigest.getInstance("SHA-256").digest(bytes).toHexString()
            allocate(filler, dir.usableSpace - 16 * 1024)
            assertTrue(dir.usableSpace < 32 * 1024)
            try {
                store.write(hash, ByteReadChannel(bytes))
                fail("Expected persistent write to report full storage")
            } catch (_: MediaStorageFull) {
                assertFalse(store.contains(hash))
            }
            store.write(hash, ByteReadChannel(bytes), budget)
            assertEquals(budget - bytes.size, reserve.length())
            store.remove(hash)
            store.reserve(0)
            allocate(extra, dir.usableSpace - 24 * 1024)
            var evictions = 0
            store.write(hash, ByteReadChannel(bytes), budget) {
                when (++evictions) {
                    1 -> true
                    2 -> victim.delete()
                    else -> false
                }
            }
            assertEquals(2, evictions)
            assertTrue(store.contains(hash))
            allocate(dir.resolve("last"), dir.usableSpace - 24 * 1024)
            try {
                store.write("0".repeat(64), ByteReadChannel(bytes), budget) { false }
                fail("Expected the temporary write to fail")
            } catch (_: IOException) {
                assertTrue(dir.walk().none { it.extension == "part" })
            }
        } finally {
            dir.deleteRecursively()
        }
    }

    private fun allocate(file: File, bytes: Long) {
        require(bytes in 1..6_000_000_000L)
        val process = ProcessBuilder("/system/bin/fallocate", "-l", bytes.toString(), file.path)
            .redirectErrorStream(true).start()
        val output = process.inputStream.bufferedReader().readText()
        check(process.waitFor() == 0) { output }
    }
}
