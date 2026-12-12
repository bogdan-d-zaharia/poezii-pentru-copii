package live.vitalist.poeziipentrucopii.core.storage

import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AndroidFileHandler(
    private val directory: File,
) : FileHandler {

    private fun targetFile(name: String): File {
        require(VALID_FILE_NAME_REGEX.matches(name)) { "Invalid file name: $name" }
        return File(directory, "$name.json")
    }

    override suspend fun loadJson(name: String): String? = withContext(Dispatchers.IO) {
        val file = targetFile(name)
        if (!file.exists()) return@withContext null
        file.readText(Charsets.UTF_8)
    }

    override suspend fun saveJson(name: String, json: String): Unit = withContext(Dispatchers.IO) {
        val file = targetFile(name)
        file.parentFile?.mkdirs()
        val temporary = File("${file.path}.tmp")
        try {
            temporary.writeText(json, Charsets.UTF_8)
            if (!temporary.renameTo(file)) {
                temporary.copyTo(file, overwrite = true)
            }
        } finally {
            if (temporary.exists()) temporary.delete()
        }
    }
}
