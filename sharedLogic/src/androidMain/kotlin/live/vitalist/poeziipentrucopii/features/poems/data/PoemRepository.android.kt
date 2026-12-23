package live.vitalist.poeziipentrucopii.features.poems.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import live.vitalist.poeziipentrucopii.database.createPoeziiDatabase
import live.vitalist.poeziipentrucopii.database.PoeziiDatabase
import live.vitalist.poeziipentrucopii.features.sections.data.SectionLocalDataSource

private var database: PoeziiDatabase? = null

@Synchronized
fun createPoemRepository(context: Context, apiClient: PoemApiClient, scope: CoroutineScope): PoemRepository {
    val db = database ?: createPoeziiDatabase(context).also { database = it }
    val network = context.getSystemService(ConnectivityManager::class.java)
    return PoemRepository(
        PoemLocalDataSource(db, Dispatchers.IO),
        SectionLocalDataSource(db, Dispatchers.IO),
        scope,
        apiClient,
        MediaCache(AndroidMediaStore(context.noBackupFilesDir, java.io.File(context.cacheDir, "pcm")), apiClient),
        onWifi = {
            network?.getNetworkCapabilities(network.activeNetwork)
                ?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
        },
    )
}
