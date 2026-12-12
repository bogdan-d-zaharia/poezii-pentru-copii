package live.vitalist.poeziipentrucopii.core.storage

interface FileHandler {
    suspend fun loadJson(name: String): String?
    suspend fun saveJson(name: String, json: String)
}

internal val VALID_FILE_NAME_REGEX = Regex("^[a-zA-Z0-9_-]+$")
