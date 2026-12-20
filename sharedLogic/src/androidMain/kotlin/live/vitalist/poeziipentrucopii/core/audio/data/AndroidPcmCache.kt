package live.vitalist.poeziipentrucopii.core.audio.data

import android.util.AtomicFile
import java.io.File
import java.io.IOException
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import live.vitalist.poeziipentrucopii.core.audio.domain.PcmAudio
import live.vitalist.poeziipentrucopii.core.audio.domain.PcmCache

class AndroidPcmCache(private val directory: File) : PcmCache {
    private fun file(hash: String): AtomicFile? {
        if (!hash.matches(Regex("[a-fA-F0-9]{64}"))) return null
        return AtomicFile(File(directory, "$hash.f32"))
    }

    override suspend fun read(sha256: String): PcmAudio? = withContext(Dispatchers.IO) {
        val file = file(sha256) ?: return@withContext null
        try {
            val bytes = ByteBuffer.wrap(file.readFully()).order(ByteOrder.LITTLE_ENDIAN)
            if (bytes.remaining() <= 8 || bytes.remaining() % 4 != 0) return@withContext null
            val rate = bytes.int
            val channels = bytes.int
            val data = bytes.asFloatBuffer()
            if (rate <= 0 || channels !in 1..2 || data.remaining() % channels != 0) return@withContext null
            PcmAudio(FloatArray(data.remaining()).also { data.get(it) }, rate, channels)
        } catch (_: IOException) {
            null
        }
    }

    override suspend fun write(sha256: String, audio: PcmAudio): Unit = withContext(Dispatchers.IO) {
        val file = file(sha256) ?: return@withContext
        try {
            val bytes = ByteBuffer.allocate(8 + audio.samples.size * 4).order(ByteOrder.LITTLE_ENDIAN)
            bytes.putInt(audio.sampleRate).putInt(audio.channels)
            bytes.asFloatBuffer().put(audio.samples)
            val stream = file.startWrite()
            try {
                stream.write(bytes.array())
                file.finishWrite(stream)
            } catch (e: IOException) {
                file.failWrite(stream)
            }
        } catch (_: IOException) {
            // Playback can continue from memory when the cache is unavailable.
        }
    }
}
