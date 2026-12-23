package live.vitalist.poeziipentrucopii.features.poems.data

import java.io.File
import java.io.IOException
import java.io.RandomAccessFile
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

// Extending with setLength alone can leave a sparse file without allocated storage.
internal suspend fun resizeReserve(file: File, bytes: Long) {
    if (file.length() == bytes) return
    try {
        RandomAccessFile(file, "rw").use { reserve ->
            if (reserve.length() > bytes) {
                reserve.setLength(bytes)
                return
            }
            reserve.seek(reserve.length())
            val zeros = ByteArray(64 * 1024)
            while (reserve.filePointer < bytes) {
                currentCoroutineContext().ensureActive()
                reserve.write(zeros, 0, minOf(zeros.size.toLong(), bytes - reserve.filePointer).toInt())
            }
            reserve.fd.sync()
        }
    } catch (_: IOException) {
        // Keep a partial reserve if the device cannot allocate the full budget.
    }
}
