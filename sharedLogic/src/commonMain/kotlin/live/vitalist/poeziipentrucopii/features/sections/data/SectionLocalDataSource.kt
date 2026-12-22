package live.vitalist.poeziipentrucopii.features.sections.data

import app.cash.sqldelight.async.coroutines.awaitAsOneOrNull
import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.withContext
import live.vitalist.poeziipentrucopii.database.PoeziiDatabase
import live.vitalist.poeziipentrucopii.database.Section_poems
import live.vitalist.poeziipentrucopii.database.Sections
import live.vitalist.poeziipentrucopii.features.sections.domain.Section

internal class SectionLocalDataSource(
    private val db: PoeziiDatabase,
    private val dispatcher: CoroutineDispatcher,
) {
    private val queries = db.sectionsQueries

    fun observeSections() = queries.selectSections()
        .asFlow().mapToList(dispatcher).distinctUntilChanged()

    suspend fun version() = withContext(dispatcher) {
        queries.selectVersion().awaitAsOneOrNull()
    }

    suspend fun replaceSections(version: Long, sections: List<Section>) =
        withContext(dispatcher) {
            db.transaction { replaceInTransaction(version, sections) }
        }

    internal suspend fun replaceInTransaction(version: Long, sections: List<Section>) {
        val current = queries.selectVersion().awaitAsOneOrNull()
        if (current != null && current >= version) return
        queries.clearSections()
        sections.forEachIndexed { index, section -> insertSection(section, index) }
        queries.saveVersion(version)
    }

    private suspend fun insertSection(section: Section, index: Int) {
        queries.insertSection(Sections(section.sectionKey, section.title, index.toLong()))
        section.poemKeys.forEachIndexed { position, key ->
            queries.insertMembership(Section_poems(section.sectionKey, key, position.toLong()))
        }
    }
}
