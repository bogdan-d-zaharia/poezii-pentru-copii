package live.vitalist.poeziipentrucopii.features.poems.presentation

import android.content.pm.ApplicationInfo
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import live.vitalist.poeziipentrucopii.R
import live.vitalist.poeziipentrucopii.features.poems.domain.PoemDetail
import live.vitalist.poeziipentrucopii.features.poems.presentation.controllers.PracticePhase
import live.vitalist.poeziipentrucopii.features.poems.presentation.widgets.DebugMic
import live.vitalist.poeziipentrucopii.features.poems.presentation.widgets.DebugTranscript
import live.vitalist.poeziipentrucopii.features.poems.presentation.widgets.PracticeDebug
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
    val debug = context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0
    val transcript = remember { mutableStateMapOf<Int, String>() }
    var lastHeard by remember { mutableStateOf("") }
    val record: (Int, String) -> Unit = { index, text ->
        lastHeard = text
        transcript[index] = text
    }
    val controller = rememberPracticeController(
        detail.content.poem, snackbar, if (debug) record else null,
    )
    val state by controller.state.collectAsState()
    val listening = state.phase == PracticePhase.LISTENING
    val hint = when {
        listening -> R.string.hint_listening_mic
        state.finished -> R.string.hint_stanza_done
        else -> R.string.hint_speak_verse
    }
    val onMic = rememberMicAction(controller, snackbar)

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
                PracticeHeader(detail.header.title, state.groupCount, state.index, isFavorite, onFavorite, onBack)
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
                        controller.verses.forEachIndexed { idx, line ->
                            VerseText(line = line, state = state.verseState(idx))
                        }
                        if (debug && state.finished) DebugTranscript(transcript, state.groupCount)
                    }
                }
                if (debug) DebugMic(lastHeard)
                PoemPracticeDock(
                    hintText = stringResource(hint),
                    isSpeaking = false,
                    isListening = listening,
                    selectedVerseCount = state.groupSize,
                    onSelectVerseCount = { size ->
                        if (state.groupSize != size) {
                            transcript.clear()
                            lastHeard = ""
                        }
                        controller.select(size)
                    },
                    onRepeat = controller::replay,
                    onMicClick = onMic,
                )
            }
            if (debug) PracticeDebug(state, controller::step)
        }
    }
}
