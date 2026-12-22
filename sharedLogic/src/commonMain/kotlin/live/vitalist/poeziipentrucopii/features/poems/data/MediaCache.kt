package live.vitalist.poeziipentrucopii.features.poems.data

import io.ktor.utils.io.ByteReadChannel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.withTimeoutOrNull

internal interface MediaStore {
    suspend fun contains(hash: String): Boolean
    suspend fun write(hash: String, source: ByteReadChannel)
    suspend fun prune(referenced: suspend (String) -> Boolean)
}

internal class MediaCache(
    val store: MediaStore,
    private val api: PoemApiClient,
    private val timeoutMs: Long = 10_000,
) {
    // Shared by repositories across Activity recreation. Never prune a pending write.
    companion object {
        val writes = Mutex()
    }

    suspend fun fetchPoem(detail: PoemDetailDto) {
        fetch(detail.header.imageSha256, detail.header.imageUrl)
        fetch(detail.backgroundImageSha256, detail.backgroundImageUrl)
        for (audio in detail.audios) fetch(audio.sha256, audio.audioUrl)
    }

    suspend fun fetch(hash: String?, url: String?) {
        if (hash == null || store.contains(hash)) return
        requireNotNull(url)
        val success = withTimeoutOrNull(timeoutMs) {
            var wait = 250L
            while (true) {
                try {
                    api.download(url) { store.write(hash, it) }
                    break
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
