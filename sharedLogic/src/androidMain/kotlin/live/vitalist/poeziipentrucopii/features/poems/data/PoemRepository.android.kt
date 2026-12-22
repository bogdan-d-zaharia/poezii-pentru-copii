package live.vitalist.poeziipentrucopii.features.poems.data

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import live.vitalist.poeziipentrucopii.core.storage.AndroidFileHandler
import live.vitalist.poeziipentrucopii.database.createPoeziiDatabase
import live.vitalist.poeziipentrucopii.database.PoeziiDatabase
import live.vitalist.poeziipentrucopii.features.sections.data.SectionLocalDataSource

private var database: PoeziiDatabase? = null

@Synchronized
fun createPoemRepository(context: Context, apiClient: PoemApiClient, scope: CoroutineScope): PoemRepository {
    val db = database ?: createPoeziiDatabase(context).also { database = it }
    return PoemRepository(
        AndroidFileHandler(context.filesDir),
        PoemLocalDataSource(db, Dispatchers.IO),
        SectionLocalDataSource(db, Dispatchers.IO),
        scope,
        apiClient,
    )
}
