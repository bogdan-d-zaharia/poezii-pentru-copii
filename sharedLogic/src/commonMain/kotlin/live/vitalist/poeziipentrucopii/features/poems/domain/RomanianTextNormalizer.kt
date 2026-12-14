package live.vitalist.poeziipentrucopii.features.poems.domain

private val DIGITS_TO_RO = mapOf(
    "0" to "zero", "1" to "unu", "2" to "doi", "3" to "trei", "4" to "patru",
    "5" to "cinci", "6" to "sase", "7" to "sapte", "8" to "opt", "9" to "noua",
    "10" to "zece", "11" to "unsprezece", "12" to "doisprezece", "13" to "treisprezece",
    "14" to "paisprezece", "15" to "cincisprezece", "16" to "saisprezece",
    "17" to "saptesprezece", "18" to "optsprezece", "19" to "nouasprezece",
    "20" to "douazeci", "30" to "treizeci", "40" to "patruzeci", "50" to "cincizeci",
    "100" to "suta",
)

internal fun normalizeWords(text: String): List<String> {
    val cleaned = text.lowercase()
        .replace('ă', 'a')
        .replace('â', 'a')
        .replace('î', 'i')
        .replace('ș', 's')
        .replace('ş', 's')
        .replace('ț', 't')
        .replace('ţ', 't')
        .replace(Regex("[^a-z0-9\\s]"), " ")
    return cleaned.split(Regex("\\s+"))
        .filter { it.isNotBlank() }
        .map { DIGITS_TO_RO[it] ?: it }
}
