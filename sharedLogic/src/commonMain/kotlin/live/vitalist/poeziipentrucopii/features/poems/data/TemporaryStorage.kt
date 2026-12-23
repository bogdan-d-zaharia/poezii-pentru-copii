package live.vitalist.poeziipentrucopii.features.poems.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

internal class TemporaryStorage(
    private val local: PoemLocalDataSource,
    private val store: MediaStore,
    val capacity: Long = 10L * 1024 * 1024,
) {
    // Collectors may overlap during navigation or Activity recreation.
    private companion object {
        val access = Mutex()
        val readers = MutableStateFlow<Map<String, Int>>(emptyMap())
    }

    suspend fun open(key: String) = access.withLock {
        local.touchTemporary(key)
        readers.update { it + (key to (it.getOrElse(key) { 0 } + 1)) }
    }

    fun close(key: String) {
        readers.update {
            val remaining = it.getValue(key) - 1
            if (remaining == 0) it - key else it + (key to remaining)
        }
    }

    suspend fun restoreReserve() {
        val hashes = local.temporaryFiles().values.flatten().toSet()
        val used = store.sizes(hashes).values.sum()
        store.reserve((capacity - used).coerceAtLeast(0))
    }

    suspend fun save(detail: PoemDetailDto) = access.withLock {
        val incoming = detail.audios.mapTo(mutableSetOf()) { it.sha256 }
        detail.backgroundImageSha256?.let(incoming::add)
        val entries = local.temporaryFiles()
        val sizes = store.sizes(entries.values.flatten().toSet() + incoming)
        require(incoming.sumOf(sizes::getValue) <= capacity)
        val protected = incoming + listOfNotNull(detail.header.imageSha256)
        var used = sizes.values.sum()
        for ((key, hashes) in entries) {
            if (used <= capacity) break
            if (key in readers.value || hashes.isEmpty()) continue
            used -= evict(key, hashes, protected)
        }
        check(used <= capacity) { "Temporary storage in use" }
        local.saveDetail(detail, temporary = true)
    }

    suspend fun evictOldest(protected: Set<String>) = access.withLock {
        val entry = local.temporaryFiles().entries.firstOrNull {
            it.key !in readers.value && it.value.isNotEmpty()
        } ?: return@withLock false
        evict(entry.key, entry.value, protected)
        true
    }

    private suspend fun evict(key: String, hashes: Set<String>, protected: Set<String>): Long {
        local.evictTemporary(key)
        var freed = 0L
        for (hash in hashes) {
            if (hash in protected || local.isImageReferenced(hash) || local.isAudioReferenced(hash)) continue
            freed += store.remove(hash)
        }
        return freed
    }
}
