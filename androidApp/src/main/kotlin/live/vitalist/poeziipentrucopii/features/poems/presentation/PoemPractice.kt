package live.vitalist.poeziipentrucopii.features.poems.presentation

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import kotlinx.coroutines.launch
import live.vitalist.poeziipentrucopii.R
import live.vitalist.poeziipentrucopii.core.speech.data.AndroidSpeechInput
import live.vitalist.poeziipentrucopii.core.speech.domain.SpeechResult
import live.vitalist.poeziipentrucopii.features.poems.domain.PoemDetail
import live.vitalist.poeziipentrucopii.features.poems.domain.VerseMatcher
import live.vitalist.poeziipentrucopii.features.poems.domain.VerseState
import live.vitalist.poeziipentrucopii.features.poems.presentation.widgets.PracticeHeader
import live.vitalist.poeziipentrucopii.features.poems.presentation.widgets.VerseText
import live.vitalist.poeziipentrucopii.ui.theme.AppColors

@Composable
internal fun PoemPractice(
    detail: PoemDetail,
    snackbar: SnackbarHostState,
    isFavorite: Boolean,
    onFavorite: () -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val speech = remember(context) { AndroidSpeechInput(context) }
    val verses = remember(detail) { detail.content.poem.lines().map(String::trim).filter(String::isNotEmpty) }
    var index by remember { mutableIntStateOf(0) }
    var listening by remember { mutableStateOf(false) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        listening = granted
        if (!granted) scope.launch { snackbar.showSnackbar(context.getString(R.string.mic_permission_required)) }
    }
    val start = {
        if (index >= verses.size) index = 0
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
            listening = true
        } else permission.launch(Manifest.permission.RECORD_AUDIO)
    }
    LaunchedEffect(listening, index) {
        if (!listening || index >= verses.size) return@LaunchedEffect
        val matcher = VerseMatcher(verses[index])
        val result = speech.listen("ro-RO", matcher::matches) {}
        listening = false
        if (result == SpeechResult.MATCH) {
            index++
            return@LaunchedEffect
        }
        val error = if (result == SpeechResult.UNAVAILABLE) R.string.speech_unavailable else R.string.mic_try_again
        snackbar.showSnackbar(context.getString(error))
    }
    val hint = when {
        listening -> R.string.hint_listening_mic
        index >= verses.size -> R.string.hint_stanza_done
        else -> R.string.hint_speak_verse
    }
    fun verseState(i: Int) = when {
        i < index -> VerseState.READ
        i == index -> VerseState.ACTIVE
        else -> VerseState.UNREAD
    }

    Scaffold(
        containerColor = AppColors.DarkSurface,
        snackbarHost = { SnackbarHost(hostState = snackbar) },
    ) { _ ->
        Box(modifier = Modifier.fillMaxSize()) {
            PoemImage(imageKey = detail.content.backgroundImageUrl ?: detail.header.imageUrl)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to AppColors.DarkSurface.copy(alpha = 0.45f),
                            0.5f to AppColors.DarkSurface.copy(alpha = 0.75f),
                            1f to AppColors.DarkSurface.copy(alpha = 0.90f),
                        ),
                    ),
            )

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                PracticeHeader(detail.header.title, verses.size, index, isFavorite, onFavorite, onBack)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Column(
                        modifier = Modifier.widthIn(max = 448.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(24.dp),
                    ) {
                        verses.forEachIndexed { idx, line ->
                            VerseText(line = line, state = verseState(idx))
                        }
                    }
                }
                PoemPracticeDock(
                    hintText = stringResource(hint),
                    isSpeaking = false,
                    isListening = listening,
                    onRepeat = start,
                    onMicClick = start,
                )
            }
        }
    }
}
