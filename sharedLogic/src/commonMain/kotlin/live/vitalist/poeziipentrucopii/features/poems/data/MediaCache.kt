package live.vitalist.poeziipentrucopii.features.poems.data

import io.ktor.utils.io.ByteReadChannel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.withTimeoutOrNull

internal interface MediaStore {
    suspend fun contains(hash: String): Boolean
    suspend fun sizes(hashes: Set<String>): Map<String, Long>
    suspend fun reserve(bytes: Long)
    suspend fun remove(hash: String): Long
    suspend fun write(
        hash: String, source: ByteReadChannel, limit: Long? = null,
        evict: (suspend () -> Boolean)? = null,
    )
    suspend fun prune(referenced: suspend (String) -> Boolean)
}

internal class MediaStorageFull : Exception()
internal class MediaTooLarge : Exception()

internal class MediaCache(
    val store: MediaStore,
    private val api: PoemApiClient,
    val timeoutMs: Long = 10_000,
) {
    // Shared by repositories across Activity recreation. Never prune a pending write.
    companion object {
        val writes = Mutex()
    }

    suspend fun fetchPoem(detail: PoemDetailDto, temporary: TemporaryStorage? = null) {
        fetch(detail.header.imageSha256, detail.header.imageUrl)
        val files = mutableMapOf<String, String?>()
        detail.backgroundImageSha256?.let { files[it] = detail.backgroundImageUrl }
        for (audio in detail.audios) files[audio.sha256] = audio.audioUrl
        val protected = files.keys + listOfNotNull(detail.header.imageSha256)
        var remaining = temporary?.capacity
        for ((hash, url) in files) {
            fetch(hash, url, remaining) { temporary?.evictOldest(protected) == true }
            if (remaining != null) {
                remaining -= store.sizes(setOf(hash)).getValue(hash)
                if (remaining < 0) throw MediaTooLarge()
            }
        }
    }

    suspend fun fetch(hash: String?, url: String?, limit: Long? = null, evict: (suspend () -> Boolean)? = null) {
        if (hash == null || store.contains(hash)) return
        requireNotNull(url)
        val success = withTimeoutOrNull(timeoutMs) {
            var wait = 250L
            while (true) {
                try {
                    api.download(url) { store.write(hash, it, limit, evict) }
                    break
                } catch (e: MediaStorageFull) {
                    throw e
                } catch (e: MediaTooLarge) {
                    throw e
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    delay(wait)
                    wait *= 2
                }
            }
            true
        }
        check(success == true) { "Media download timed out" }
    }
}
