package live.vitalist.poeziipentrucopii.features.poems.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import live.vitalist.poeziipentrucopii.features.poems.domain.DownloadMode
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import live.vitalist.poeziipentrucopii.database.createPoeziiDatabase
import live.vitalist.poeziipentrucopii.database.PoeziiDatabase
import live.vitalist.poeziipentrucopii.features.sections.data.SectionLocalDataSource

private val Context.settings by preferencesDataStore("settings")
private val modeKey = stringPreferencesKey("download_mode")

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
        readMode = {
            val name = context.settings.data.first()[modeKey]
            DownloadMode.entries.find { it.name == name } ?: DownloadMode.ONLINE_CACHED
        },
        writeMode = { mode -> context.settings.edit { it[modeKey] = mode.name } },
        online = {
            val capabilities = network?.getNetworkCapabilities(network.activeNetwork)
            capabilities != null &&
                capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        },
        onWifi = {
            network?.getNetworkCapabilities(network.activeNetwork)
                ?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
        },
    )
}
