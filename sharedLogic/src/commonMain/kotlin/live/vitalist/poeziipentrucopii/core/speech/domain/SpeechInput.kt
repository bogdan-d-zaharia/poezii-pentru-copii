package live.vitalist.poeziipentrucopii.core.speech.domain

enum class SpeechResult { MATCH, RETRY, UNAVAILABLE, ERROR }

interface SpeechInput {
    suspend fun listen(
        language: String,
        matches: (List<String>) -> Boolean,
        onHeard: (String) -> Unit,
    ): SpeechResult
}
