package live.vitalist.poeziipentrucopii.core.localization

import live.vitalist.poeziipentrucopii.core.localization.domain.availableLanguages

class LocalizationState(
    systemLanguageCode: String = DEFAULT_LANGUAGE,
) {
    private var appLanguage: String? = null
    private var currentSystemLanguage: String = resolveSupported(systemLanguageCode)

    val currentLanguage: String
        get() = appLanguage ?: currentSystemLanguage

    fun setLanguage(newCode: String): Boolean {
        if (!availableLanguages.containsKey(newCode)) return false
        appLanguage = newCode
        return true
    }

    fun onSystemLanguageChanged(systemLanguageCode: String) {
        currentSystemLanguage = resolveSupported(systemLanguageCode)
    }

    private fun resolveSupported(code: String): String {
        return if (availableLanguages.containsKey(code)) code else DEFAULT_LANGUAGE
    }

    companion object {
        const val DEFAULT_LANGUAGE = "ro"
    }
}
