package live.vitalist.poeziipentrucopii

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import live.vitalist.poeziipentrucopii.core.routing.AppRouter
import live.vitalist.poeziipentrucopii.features.poems.data.PoemApiClient
import live.vitalist.poeziipentrucopii.features.poems.data.createPoemRepository
import live.vitalist.poeziipentrucopii.ui.theme.PoeziiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)

        setContent {
            val scope = rememberCoroutineScope()
            val repository = remember(scope) {
                createPoemRepository(
                    context = applicationContext,
                    scope = scope,
                    apiClient = PoemApiClient(baseUrl = BuildConfig.API_BASE_URL),
                )
            }
            LaunchedEffect(repository) {
                repository.loadFavorites()
            }
            LaunchedEffect(repository) {
                runCatching { repository.loadHome() }
            }
            PoeziiTheme {
                AppRouter(repository = repository)
            }
        }
    }
}
