package live.vitalist.poeziipentrucopii.features.poems.presentation

import android.content.pm.ApplicationInfo
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import live.vitalist.poeziipentrucopii.R
import live.vitalist.poeziipentrucopii.features.poems.data.PoemRepository
import live.vitalist.poeziipentrucopii.features.poems.domain.PoemDetail
import live.vitalist.poeziipentrucopii.features.poems.presentation.controllers.PracticePhase
import live.vitalist.poeziipentrucopii.features.poems.presentation.widgets.DebugMic
import live.vitalist.poeziipentrucopii.features.poems.presentation.widgets.DebugTranscript
import live.vitalist.poeziipentrucopii.features.poems.presentation.widgets.PracticeDebug
import live.vitalist.poeziipentrucopii.features.poems.presentation.widgets.PracticeHeader
import live.vitalist.poeziipentrucopii.features.poems.presentation.widgets.PracticeLayout

@Composable
internal fun PoemPractice(
    detail: PoemDetail,
    repository: PoemRepository,
    snackbar: SnackbarHostState,
    isFavorite: Boolean,
    onFavorite: () -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val debug = context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0
    val transcript = remember { mutableStateMapOf<Int, String>() }
    var lastHeard by remember { mutableStateOf("") }
    val audio = detail.content.audios.firstOrNull { it.voiceId == "antonia" }
        ?: detail.content.audios.firstOrNull()
    val record: (Int, String) -> Unit = { index, text ->
        lastHeard = text
        transcript[index] = text
    }
    val controller = rememberPracticeController(
        detail.content.poem, audio, repository, snackbar, if (debug) record else null,
    )
    val state by controller.state.collectAsState()
    val listening = state.phase == PracticePhase.LISTENING
    val playing = state.phase == PracticePhase.PLAYING
    val hint = when {
        listening -> R.string.hint_listening_mic
        playing -> R.string.hint_listening_verse
        state.finished -> R.string.hint_stanza_done
        else -> R.string.hint_speak_verse
    }
    val onMic = rememberMicAction(controller, snackbar)

    PracticeLayout(
        imageUrl = detail.content.backgroundImageUrl ?: detail.header.imageUrl,
        verses = controller.verses,
        verseState = state::verseState,
        snackbar = snackbar,
        header = {
            PracticeHeader(detail.header.title, state.groupCount, state.index, isFavorite, onFavorite, onBack)
        },
        controls = {
            if (debug) DebugMic(lastHeard)
            PoemPracticeDock(
                hintText = stringResource(hint),
                isSpeaking = playing,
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
        },
        transcript = { if (debug && state.finished) DebugTranscript(transcript, state.groupCount) },
        debug = { if (debug) PracticeDebug(state, controller::step) },
    )
}
