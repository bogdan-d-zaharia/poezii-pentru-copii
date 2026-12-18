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
import live.vitalist.poeziipentrucopii.core.speech.domain.SpeechInput
import live.vitalist.poeziipentrucopii.core.speech.domain.SpeechResult
import live.vitalist.poeziipentrucopii.features.poems.domain.buildVerseGroups
import live.vitalist.poeziipentrucopii.features.poems.domain.VerseMatcher

class PracticeController(
    private val scope: CoroutineScope,
    val verses: List<String>,
    private val speech: SpeechInput,
    private val canListen: () -> Boolean,
    private val onError: (SpeechResult) -> Unit,
    private val onHeard: ((Int, String) -> Unit)?,
) {
    private val current = MutableStateFlow(PracticeState(verses.size))
    val state = current.asStateFlow()
    private var session: Job? = null

    fun replay() = start(current.value.replay())
    fun listen() = start(current.value.replay())
    fun step(delta: Int) = start(current.value.moveTo(current.value.index + delta))
    fun select(size: Int) {
        if (size != current.value.groupSize) start(current.value.select(size))
    }

    fun stop() {
        session?.cancel()
        current.value = current.value.copy(phase = PracticePhase.IDLE)
    }

    private fun start(next: PracticeState) {
        stop()
        current.value = next
        if (next.finished) return
        session = scope.launch {
            try {
                practice(next)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                current.value = current.value.copy(phase = PracticePhase.IDLE)
                onError(SpeechResult.ERROR)
            }
        }
    }

    private suspend fun practice(initial: PracticeState) {
        val groups = buildVerseGroups(verses, initial.groupSize)
        val matchers = groups.map { VerseMatcher(it.text) }
        var position = initial

        var previousAttempts = ""
        while (!position.finished) {
            val matcher = matchers[position.index]
            if (!canListen()) return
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
                }
                SpeechResult.RETRY -> {
                    previousAttempts = transcript
                    delay(300)
                }
                else -> {
                    current.value = position
                    onError(result)
                    return
                }
            }
        }
    }
}
