package live.vitalist.poeziipentrucopii.features.settings

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import live.vitalist.poeziipentrucopii.R
import live.vitalist.poeziipentrucopii.features.poems.data.DownloadPhase
import live.vitalist.poeziipentrucopii.features.poems.data.DownloadStatus
import live.vitalist.poeziipentrucopii.features.poems.domain.DownloadMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ModeSelector(mode: DownloadMode, select: (DownloadMode) -> Unit) {
    Text(stringResource(R.string.download_mode), style = MaterialTheme.typography.titleMedium)
    val modes = DownloadMode.entries
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        modes.forEachIndexed { index, option ->
            val label = when (option) {
                DownloadMode.ONLINE_ONLY -> R.string.mode_online
                DownloadMode.ONLINE_CACHED -> R.string.mode_cache
                DownloadMode.OFFLINE_WIFI_ONLY -> R.string.mode_wifi
                DownloadMode.OFFLINE_FULLY -> R.string.mode_all
            }
            SegmentedButton(
                selected = mode == option,
                onClick = { if (mode != option) select(option) },
                shape = SegmentedButtonDefaults.itemShape(index, modes.size),
                icon = {},
                contentPadding = PaddingValues(horizontal = 2.dp),
            ) { Text(stringResource(label)) }
        }
    }
    val description = when (mode) {
        DownloadMode.ONLINE_ONLY -> R.string.online_info
        DownloadMode.ONLINE_CACHED -> R.string.cache_info
        DownloadMode.OFFLINE_WIFI_ONLY -> R.string.wifi_info
        DownloadMode.OFFLINE_FULLY -> R.string.all_info
    }
    Text(stringResource(description), color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
internal fun DownloadProgress(status: DownloadStatus, retry: () -> Unit) {
    val label = when (status.phase) {
        DownloadPhase.IDLE -> return
        DownloadPhase.COMPLETE -> R.string.download_complete
        DownloadPhase.RUNNING -> R.string.download_running
        DownloadPhase.OFFLINE -> R.string.download_offline
        DownloadPhase.WAITING_WIFI -> R.string.download_wifi
        DownloadPhase.FULL -> R.string.download_full
        DownloadPhase.FAILED -> R.string.download_failed
    }
    Text(stringResource(label, status.saved, status.total))
    if (status.phase == DownloadPhase.RUNNING) {
        LinearProgressIndicator(
            progress = { status.saved.toFloat() / status.total },
            modifier = Modifier.fillMaxWidth(),
        )
    } else if (status.phase != DownloadPhase.COMPLETE) {
        Button(onClick = retry) { Text(stringResource(R.string.download_retry)) }
    }
}
