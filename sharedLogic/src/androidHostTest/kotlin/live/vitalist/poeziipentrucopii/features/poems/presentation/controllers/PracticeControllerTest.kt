package live.vitalist.poeziipentrucopii.features.poems.presentation.controllers

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import live.vitalist.poeziipentrucopii.core.speech.domain.SpeechInput
import live.vitalist.poeziipentrucopii.core.speech.domain.SpeechResult

class PracticeControllerTest {
    @Test
    fun stoppingCancelsRecognitionAndKeepsCurrentGroup() = runBlocking {
        var closed = false
        val input = object : SpeechInput {
            override suspend fun listen(
                language: String,
                matches: (List<String>) -> Boolean,
                onHeard: (String) -> Unit,
            ): SpeechResult {
                if (matches(listOf("Primul vers"))) return SpeechResult.MATCH
                try {
                    awaitCancellation()
                } finally {
                    closed = true
                }
            }
        }
        val controller = PracticeController(
            this, listOf("Primul vers", "Următoarea propoziție"), emptyList(),
            input, { true }, { error("Unexpected error") }, { _, _ -> },
        )
        controller.listen()
        yield()
        assertEquals(PracticePhase.LISTENING, controller.state.value.phase)
        controller.stop()
        yield()
        assertTrue(closed)
        assertEquals(PracticeState(2, index = 1), controller.state.value)
    }
}
