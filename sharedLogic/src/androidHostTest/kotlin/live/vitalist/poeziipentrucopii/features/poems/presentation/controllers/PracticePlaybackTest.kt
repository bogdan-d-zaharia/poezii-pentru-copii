package live.vitalist.poeziipentrucopii.features.poems.presentation.controllers

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import live.vitalist.poeziipentrucopii.core.speech.domain.SpeechInput
import live.vitalist.poeziipentrucopii.core.speech.domain.SpeechResult

class PracticePlaybackTest {
    private val events = mutableListOf<String>()
    private val speech = object : SpeechInput {
        override suspend fun listen(
            language: String,
            matches: (List<String>) -> Boolean,
            onHeard: (String) -> Unit,
        ): SpeechResult {
            events += "mic"
            return SpeechResult.MATCH
        }
    }

    @Test
    fun replayCancelsOldPlaybackBeforeListening() = runBlocking {
        val controller = PracticeController(
            this, listOf("A", "B"), listOf(100, 250), speech, { true },
            { error("Unexpected error") }, { _, _ -> },
        ) { interval ->
            events += "play ${interval?.startMs}"
            if (events.size == 1) {
                try {
                    awaitCancellation()
                } finally {
                    events += "cancel"
                }
            }
        }
        controller.replay()
        yield()
        controller.replay()
        yield()
        assertEquals(listOf("play 0", "cancel", "play 0", "mic", "play 100", "mic"), events)
        assertTrue(controller.state.value.finished)
    }

    @Test
    fun untimedAudioPlaysOnceBeforeTextPractice() = runBlocking {
        val controller = PracticeController(
            this, listOf("A", "B"), emptyList(), speech, { true },
            { error("Unexpected error") }, { _, _ -> },
        ) { interval ->
            assertEquals(null, interval)
            events += "full"
        }
        controller.replay()
        yield()
        assertEquals(listOf("full", "mic", "mic"), events)
    }
}
