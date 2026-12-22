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

internal class AndroidMediaStore(private val root: File, private val pcm: File) : MediaStore {
    override suspend fun contains(hash: String) = withContext(Dispatchers.IO) {
        mediaFile(root, hash).isFile
    }

    override suspend fun write(hash: String, source: ByteReadChannel) = withContext(Dispatchers.IO) {
        val target = mediaFile(root, hash)
        val dir = checkNotNull(target.parentFile)
        check(dir.isDirectory || dir.mkdirs())
        val temp = File.createTempFile("download-", ".part", dir)
        try {
            val digest = MessageDigest.getInstance("SHA-256")
            val buffer = ByteArray(32 * 1024)
            temp.outputStream().use { out ->
                while (true) {
                    currentCoroutineContext().ensureActive()
                    val count = source.readAvailable(buffer)
                    if (count < 0) break
                    digest.update(buffer, 0, count)
                    out.write(buffer, 0, count)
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
            file.delete()
            File(pcm, "$hash.f32").delete()
        }
    }
}
