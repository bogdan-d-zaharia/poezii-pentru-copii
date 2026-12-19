package live.vitalist.poeziipentrucopii.core.speech.data

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine
import live.vitalist.poeziipentrucopii.core.speech.domain.SpeechInput
import live.vitalist.poeziipentrucopii.core.speech.domain.SpeechResult

class AndroidSpeechInput(private val context: Context) : SpeechInput {
    override suspend fun listen(
        language: String,
        matches: (List<String>) -> Boolean,
        onHeard: (String) -> Unit,
    ): SpeechResult {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) return SpeechResult.UNAVAILABLE
        val recognizer = SpeechRecognizer.createSpeechRecognizer(context)
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, language)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
        }
        try {
            return suspendCancellableCoroutine { result ->
                recognizer.setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) = Unit
                    override fun onBeginningOfSpeech() = Unit
                    override fun onRmsChanged(rmsdB: Float) = Unit
                    override fun onBufferReceived(buffer: ByteArray?) = Unit
                    override fun onEndOfSpeech() = Unit
                    override fun onEvent(eventType: Int, params: Bundle?) = Unit

                    override fun onPartialResults(partialResults: Bundle?) = checkText(partialResults, false)
                    override fun onResults(results: Bundle?) = checkText(results, true)

                    private fun checkText(data: Bundle?, finalResult: Boolean) {
                        if (!result.isActive) return
                        val texts = data?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION).orEmpty()
                        texts.firstOrNull()?.let(onHeard)
                        if (matches(texts)) result.resume(SpeechResult.MATCH)
                        else if (finalResult) result.resume(SpeechResult.RETRY)
                    }

                    override fun onError(error: Int) {
                        if (!result.isActive) return
                        val reason = when (error) {
                            SpeechRecognizer.ERROR_NO_MATCH,
                            SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> SpeechResult.RETRY
                            else -> SpeechResult.ERROR
                        }
                        result.resume(reason)
                    }
                })
                recognizer.startListening(intent)
            }
        } finally {
            try {
                recognizer.cancel()
            } finally {
                recognizer.destroy()
            }
        }
    }
}
