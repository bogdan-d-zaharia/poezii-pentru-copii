package live.vitalist.poeziipentrucopii.features.poems.presentation

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import live.vitalist.poeziipentrucopii.features.poems.domain.PoemAudio
import live.vitalist.poeziipentrucopii.features.poems.data.poemMediaFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.launch
import live.vitalist.poeziipentrucopii.R
import live.vitalist.poeziipentrucopii.core.speech.data.AndroidSpeechInput
import live.vitalist.poeziipentrucopii.features.poems.presentation.controllers.PracticeError
import live.vitalist.poeziipentrucopii.features.poems.presentation.controllers.PracticeController

private fun Context.canRecord() =
    ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED

@Composable
internal fun rememberPracticeController(
    poem: String,
    audio: PoemAudio?,
    snackbar: SnackbarHostState,
    onHeard: ((Int, String) -> Unit)?,
): PracticeController {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val playback = remember(poem, audio, context) {
        audio?.let {
            VersePlayback(context.cacheDir, it) { hash ->
                withContext(Dispatchers.IO) { context.poemMediaFile(hash).readBytes() }
            }
        }
    }
    val controller = remember(poem, playback, context) {
        PracticeController(
            scope = scope,
            verses = poem.lines().map(String::trim).filter(String::isNotEmpty),
            ends = audio?.verseEndMs.orEmpty(),
            play = playback?.let { it::play },
            speech = AndroidSpeechInput(context),
            canListen = context::canRecord,
            onError = { result ->
                val message = when (result) {
                    PracticeError.UNAVAILABLE -> R.string.speech_unavailable
                    PracticeError.PLAYBACK -> R.string.audio_playback_failed
                    PracticeError.SPEECH -> R.string.mic_try_again
                }
                scope.launch { snackbar.showSnackbar(context.getString(message)) }
            },
            onHeard = onHeard,
        )
    }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(controller, lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) controller.stop()
        }
        lifecycle.addObserver(observer)
        onDispose {
            lifecycle.removeObserver(observer)
            controller.stop()
            playback?.release()
        }
    }
    LaunchedEffect(controller) { if (playback != null) controller.replay() }
    return controller
}

@Composable
internal fun rememberMicAction(controller: PracticeController, snackbar: SnackbarHostState): () -> Unit {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) controller.listen()
        else scope.launch { snackbar.showSnackbar(context.getString(R.string.mic_permission_required)) }
    }
    return {
        if (context.canRecord()) controller.listen()
        else launcher.launch(Manifest.permission.RECORD_AUDIO)
    }
}
