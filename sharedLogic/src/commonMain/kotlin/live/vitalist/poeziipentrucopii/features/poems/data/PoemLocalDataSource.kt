package live.vitalist.poeziipentrucopii.features.poems.data

import app.cash.sqldelight.async.coroutines.awaitAsList
import app.cash.sqldelight.async.coroutines.awaitAsOne
import app.cash.sqldelight.async.coroutines.awaitAsOneOrNull
import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import live.vitalist.poeziipentrucopii.database.Poem_audios
import live.vitalist.poeziipentrucopii.database.Poem_contents
import live.vitalist.poeziipentrucopii.database.Poem_headers
import live.vitalist.poeziipentrucopii.database.PoeziiDatabase
import live.vitalist.poeziipentrucopii.features.sections.domain.Section
import live.vitalist.poeziipentrucopii.features.sections.data.SectionLocalDataSource

internal class PoemLocalDataSource(
    private val db: PoeziiDatabase,
    private val dispatcher: CoroutineDispatcher,
) {
    private val poems = db.poemsQueries
    private val details = db.detailsQueries

    suspend fun clearDetails() = withContext(dispatcher) {
        details.clearDetails()
    }

    suspend fun keepAllDetails() = withContext(dispatcher) {
        db.temporaryQueries.keepAll()
    }

    suspend fun touchTemporary(key: String) = withContext(dispatcher) {
        db.temporaryQueries.touch(key)
    }

    suspend fun evictTemporary(key: String) = withContext(dispatcher) {
        db.temporaryQueries.evict(key)
    }

    suspend fun temporaryFiles() = withContext(dispatcher) {
        val files = linkedMapOf<String, MutableSet<String>>()
        for (row in db.temporaryQueries.orderedFiles().awaitAsList()) {
            val hashes = files.getOrPut(row.poem_key) { mutableSetOf() }
            row.background_image_sha256?.let(hashes::add)
            row.sha256?.let(hashes::add)
        }
        files
    }

    fun observeFavoriteIds() = db.favoritesQueries.selectFavoriteIds()
        .asFlow().mapToList(dispatcher).map { it.toSet() }

    suspend fun addFavorite(poemKey: String): Unit = withContext(dispatcher) {
        db.favoritesQueries.addFavorite(poemKey)
    }

    suspend fun removeFavorite(poemKey: String): Unit = withContext(dispatcher) {
        db.favoritesQueries.removeFavorite(poemKey)
    }

    fun observeHeaders() = poems.selectHeaders()
        .asFlow().mapToList(dispatcher)

    fun observeDetail(poemKey: String) = details.selectDetail(poemKey)
        .asFlow().mapToList(dispatcher).distinctUntilChanged()

    suspend fun isImageReferenced(sha256: String): Boolean = withContext(dispatcher) {
        db.mediaQueries.isImageReferenced(sha256).awaitAsOne()
    }

    suspend fun isAudioReferenced(sha256: String): Boolean = withContext(dispatcher) {
        db.mediaQueries.isAudioReferenced(sha256).awaitAsOne()
    }

    suspend fun hasContent(poemKey: String) = withContext(dispatcher) {
        details.hasContent(poemKey).awaitAsOne()
    }

    suspend fun versions() = withContext(dispatcher) {
        poems.selectVersions().awaitAsList()
    }

    suspend fun applySync(response: SyncResponse, sections: SectionLocalDataSource) = withContext(dispatcher) {
        db.transaction {
            response.sections?.let { snapshot ->
                sections.replaceInTransaction(snapshot.version, snapshot.sections.map {
                    Section(it.sectionKey, it.title, it.poemKeys)
                })
            }
            val versions = if (response.poems.isEmpty()) emptyMap() else
                poems.selectVersions().awaitAsList().associate { it.poem_key to it.version }
            for ((key, header) in response.poems) {
                require(key == header.poemKey)
                val previous = versions[key]
                if (previous != null && previous >= header.version) continue
                if (previous != null) {
                    details.deleteContent(key)
                }
                saveHeader(header.toLocalHeader(), previous == null)
            }
            for ((key, version) in response.deleted?.poems.orEmpty()) {
                poems.deleteHeaderAtVersion(key, version)
            }
        }
    }

    suspend fun saveDetail(
        header: Poem_headers,
        content: Poem_contents,
        audios: List<Poem_audios>,
        requireExisting: Boolean = false,
        temporary: Boolean = false,
    ) = withContext(dispatcher) {
        val key = header.poem_key
        require(content.poem_key == key && audios.all { it.poem_key == key })
        db.transaction {
            val version = details.selectVersion(key).awaitAsOneOrNull()
            if (requireExisting && version == null) return@transaction
            if (version != null && version > header.version) return@transaction
            saveHeader(header, version == null)
            details.saveContent(content)
            for (audio in audios) details.insertAudio(audio)
            if (temporary) db.temporaryQueries.markTemporary(key)
        }
    }

    private suspend fun saveHeader(header: Poem_headers, isNew: Boolean) = with(header) {
        if (isNew) return@with poems.insertHeader(header)
        poems.updateHeader(
            title, description, author, source, image_sha256, language, version, verse_count, poem_key,
        )
    }
}
