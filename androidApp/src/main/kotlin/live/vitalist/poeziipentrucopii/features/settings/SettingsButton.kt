package live.vitalist.poeziipentrucopii.features.settings

import androidx.compose.foundation.layout.*
import kotlinx.coroutines.launch
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import live.vitalist.poeziipentrucopii.R
import live.vitalist.poeziipentrucopii.features.poems.data.DownloadPhase
import live.vitalist.poeziipentrucopii.features.poems.data.PoemRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsButton(repository: PoemRepository) {
    var open by rememberSaveable { mutableStateOf(false) }
    val status by repository.downloadStatus.collectAsState()
    FilledTonalIconButton(onClick = { open = true }, modifier = Modifier.size(48.dp)) {
        BadgedBox(badge = { if (status.hasError) Badge() }) {
            val label = if (status.hasError) R.string.settings_error else R.string.settings_title
            Icon(painterResource(R.drawable.ic_settings), stringResource(label))
        }
    }
    if (!open) return
    val mode by repository.mode.collectAsState()
    val scope = rememberCoroutineScope()
    var confirm by remember { mutableStateOf(false) }
    var clearResult by remember { mutableStateOf<Int?>(null) }
    ModalBottomSheet(onDismissRequest = { open = false }) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(stringResource(R.string.settings_title), style = MaterialTheme.typography.headlineMedium)
            ModeSelector(mode) {
                clearResult = null
                repository.selectMode(it)
            }
            DownloadProgress(status) {
                clearResult = null
                repository.retryDownloads()
            }
            HorizontalDivider()
            OutlinedButton(
                onClick = { confirm = true },
                enabled = status.phase != DownloadPhase.RUNNING,
                modifier = Modifier.fillMaxWidth(),
            ) { Text(stringResource(R.string.clear_downloads)) }
            clearResult?.let { Text(stringResource(it)) }
        }
    }
    if (confirm) AlertDialog(
        onDismissRequest = { confirm = false },
        title = { Text(stringResource(R.string.clear_downloads)) },
        text = { Text(stringResource(R.string.clear_downloads_info)) },
        dismissButton = {
            TextButton(onClick = { confirm = false }) { Text(stringResource(android.R.string.cancel)) }
        },
        confirmButton = {
            TextButton(onClick = {
                confirm = false
                scope.launch {
                    val ok = repository.clearDownloads()
                    clearResult = if (ok) R.string.clear_done else R.string.clear_failed
                }
            }) { Text(stringResource(R.string.clear_confirm)) }
        },
    )
}
