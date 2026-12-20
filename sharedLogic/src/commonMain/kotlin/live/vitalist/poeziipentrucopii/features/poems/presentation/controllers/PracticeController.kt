package live.vitalist.poeziipentrucopii.features.poems.presentation.controllers

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import live.vitalist.poeziipentrucopii.core.speech.domain.SpeechInput
import live.vitalist.poeziipentrucopii.core.speech.domain.SpeechResult
import live.vitalist.poeziipentrucopii.features.poems.domain.AudioInterval
import live.vitalist.poeziipentrucopii.features.poems.domain.buildVerseGroups
import live.vitalist.poeziipentrucopii.features.poems.domain.VerseMatcher

enum class PracticeError { PLAYBACK, SPEECH, UNAVAILABLE }

class PracticeController(
    private val scope: CoroutineScope,
    val verses: List<String>,
    private val ends: List<Int>,
    private val speech: SpeechInput,
    private val canListen: () -> Boolean,
    private val onError: (PracticeError) -> Unit,
    private val onHeard: ((Int, String) -> Unit)?,
    private val play: (suspend (AudioInterval?) -> Unit)? = null,
) {
    private val current = MutableStateFlow(PracticeState(verses.size))
    val state = current.asStateFlow()
    private val sessionLock = Mutex()
    private var session: Job? = null

    fun replay() = start(current.value.replay())
    fun listen() = start(current.value.replay(), listenFirst = true)
    fun step(delta: Int) = start(current.value.moveTo(current.value.index + delta))
    fun select(size: Int) {
        if (size != current.value.groupSize) start(current.value.select(size))
    }

    fun stop() {
        session?.cancel()
        current.value = current.value.copy(phase = PracticePhase.IDLE)
    }

    private fun start(next: PracticeState, listenFirst: Boolean = false) {
        stop()
        current.value = next
        if (next.finished) return
        session = scope.launch {
            try {
                sessionLock.withLock { practice(next, listenFirst) }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                currentCoroutineContext().ensureActive()
                val playing = current.value.phase == PracticePhase.PLAYING
                current.value = current.value.copy(phase = PracticePhase.IDLE)
                onError(if (playing) PracticeError.PLAYBACK else PracticeError.SPEECH)
            }
        }
    }

    private suspend fun practice(initial: PracticeState, listenFirst: Boolean) {
        val groups = buildVerseGroups(verses, ends, initial.groupSize)
        val matchers = groups.map { VerseMatcher(it.text) }
        var position = initial
        var skipPlayback = listenFirst
        var previousAttempts = ""
        while (!position.finished) {
            val matcher = matchers[position.index]
            val group = groups[position.index]
            if (!skipPlayback && play != null && (group.audio != null || position.index == 0)) {
                current.value = position.copy(phase = PracticePhase.PLAYING)
                play(group.audio)
                currentCoroutineContext().ensureActive()
                current.value = position
            }
            if (!canListen()) {
                current.value = position
                return
            }
            current.value = position.copy(phase = PracticePhase.LISTENING)
            var transcript = previousAttempts
            val result = speech.listen("ro-RO", matcher::matches) { text ->
                if (onHeard == null || text.isBlank()) return@listen
                transcript = if (previousAttempts.isEmpty()) text else "$previousAttempts | $text"
                onHeard(position.index, transcript)
            }
            currentCoroutineContext().ensureActive()
            when (result) {
                SpeechResult.MATCH -> {
                    previousAttempts = ""
                    position = position.advance()
                    current.value = position
                    skipPlayback = false
                }
                SpeechResult.RETRY -> {
                    previousAttempts = transcript
                    skipPlayback = true
                    delay(300)
                }
                else -> {
                    current.value = position
                    onError(if (result == SpeechResult.UNAVAILABLE) PracticeError.UNAVAILABLE else PracticeError.SPEECH)
                    return
                }
            }
        }
    }
}
