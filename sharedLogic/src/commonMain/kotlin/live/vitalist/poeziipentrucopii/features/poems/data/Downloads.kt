package live.vitalist.poeziipentrucopii.features.poems.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import live.vitalist.poeziipentrucopii.features.poems.domain.DownloadMode

enum class DownloadPhase { IDLE, WAITING_WIFI, OFFLINE, RUNNING, COMPLETE, FULL, FAILED }

data class DownloadStatus(
    val phase: DownloadPhase = DownloadPhase.IDLE,
    val saved: Int = 0,
    val total: Int = 0,
) {
    val hasError get() = phase == DownloadPhase.FULL || phase == DownloadPhase.FAILED
}

internal enum class MediaResult { OK, FAILED, FULL }

internal class Downloads(
    private val local: PoemLocalDataSource,
    private val online: () -> Boolean,
    private val onWifi: () -> Boolean,
    private val load: suspend (String) -> MediaResult,
) {
    val mode = MutableStateFlow(DownloadMode.ONLINE_CACHED)
    val status = MutableStateFlow(DownloadStatus())
    private val queue = Mutex()

    private fun phase() = when {
        mode.value == DownloadMode.ONLINE_ONLY || mode.value == DownloadMode.ONLINE_CACHED -> DownloadPhase.IDLE
        !online() -> DownloadPhase.OFFLINE
        mode.value == DownloadMode.OFFLINE_WIFI_ONLY && !onWifi() -> DownloadPhase.WAITING_WIFI
        else -> DownloadPhase.RUNNING
    }

    fun canPrefetch() = phase() == DownloadPhase.RUNNING

    suspend fun run() = queue.withLock {
        if (phase() == DownloadPhase.IDLE) {
            status.value = DownloadStatus()
            return@withLock
        }
        val rows = local.versions()
        val missing = rows.filterNot { it.has_content }.map { it.poem_key }
        var saved = rows.size - missing.size
        fun report(state: DownloadPhase) {
            status.value = DownloadStatus(state, saved, rows.size)
        }
        if (rows.isEmpty()) return@withLock report(DownloadPhase.IDLE)
        val retry = mutableListOf<String>()
        for (batch in listOf(missing, retry)) {
            for (key in batch) {
                val current = phase()
                report(current)
                if (current != DownloadPhase.RUNNING) return@withLock
                when (load(key)) {
                    MediaResult.FULL -> return@withLock report(DownloadPhase.FULL)
                    MediaResult.OK -> saved++
                    MediaResult.FAILED -> if (batch !== retry) retry.add(key)
                }
            }
        }
        report(if (saved == rows.size) DownloadPhase.COMPLETE else DownloadPhase.FAILED)
    }
}
