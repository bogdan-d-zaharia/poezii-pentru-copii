package live.vitalist.poeziipentrucopii.features.poems.data

import android.content.Context
import io.ktor.utils.io.ByteReadChannel
import io.ktor.utils.io.readAvailable
import java.io.File
import java.security.MessageDigest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

private val sha256 = Regex("[0-9a-f]{64}")

fun Context.poemMediaFile(hash: String): File = mediaFile(noBackupFilesDir, hash)

private fun mediaFile(root: File, hash: String): File {
    require(sha256.matches(hash))
    return File(File(root, "poem-media"), hash)
}

internal class AndroidMediaStore(
    private val root: File,
    private val pcm: File,
    private val availableBytes: (File) -> Long = { it.usableSpace },
) : MediaStore {
    override suspend fun sizes(hashes: Set<String>) = withContext(Dispatchers.IO) {
        hashes.associateWith { mediaFile(root, it).length() }
    }

    override suspend fun reserve(bytes: Long) = withContext(Dispatchers.IO) {
        resizeReserve(File(root, "poem-media.reserve"), bytes)
    }

    override suspend fun contains(hash: String) = withContext(Dispatchers.IO) {
        mediaFile(root, hash).isFile
    }

    override suspend fun remove(hash: String) = withContext(Dispatchers.IO) {
        val file = mediaFile(root, hash)
        val bytes = file.length()
        if (!file.delete()) return@withContext 0L
        File(pcm, "$hash.f32").delete()
        bytes
    }

    override suspend fun write(
        hash: String, source: ByteReadChannel, limit: Long?, evict: (suspend () -> Boolean)?,
    ) = withContext(Dispatchers.IO) {
        val target = mediaFile(root, hash)
        val dir = checkNotNull(target.parentFile)
        check(dir.isDirectory || dir.mkdirs())
        val temp = File.createTempFile("download-", ".part", dir)
        try {
            val digest = MessageDigest.getInstance("SHA-256")
            val buffer = ByteArray(32 * 1024)
            val reserve = File(root, "poem-media.reserve")
            val initial = reserve.length()
            var written = 0L
            temp.outputStream().use { out ->
                while (true) {
                    currentCoroutineContext().ensureActive()
                    val count = source.readAvailable(buffer)
                    if (count < 0) break
                    written += count
                    if (limit == null && availableBytes(dir) < count) throw MediaStorageFull()
                    if (limit != null) {
                        if (written > limit) throw MediaTooLarge()
                        if (written - count < initial) resizeReserve(reserve, (initial - written).coerceAtLeast(0))
                        while (availableBytes(dir) < count) {
                            if (evict?.invoke() != true) throw java.io.IOException("Insufficient media storage")
                            currentCoroutineContext().ensureActive()
                        }
                    }
                    digest.update(buffer, 0, count)
                    try {
                        out.write(buffer, 0, count)
                    } catch (e: java.io.IOException) {
                        if (limit == null && (availableBytes(dir) < count || e.message?.contains("ENOSPC") == true)) {
                            throw MediaStorageFull()
                        }
                        throw e
                    }
                }
            }
            check(digest.digest().toHexString() == hash) { "Invalid media digest" }
            currentCoroutineContext().ensureActive()
            check(temp.renameTo(target))
        } finally {
            temp.delete()
        }
    }

    override suspend fun prune(referenced: suspend (String) -> Boolean) = withContext(Dispatchers.IO) {
        for (file in File(root, "poem-media").listFiles().orEmpty()) {
            val hash = file.name
            if (hash.endsWith(".part")) file.delete()
            if (!sha256.matches(hash) || referenced(hash)) continue
            remove(hash)
        }
    }
}
