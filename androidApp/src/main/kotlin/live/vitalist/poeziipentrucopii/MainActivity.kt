package live.vitalist.poeziipentrucopii

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import live.vitalist.poeziipentrucopii.core.routing.AppRouter
import live.vitalist.poeziipentrucopii.core.storage.AndroidFileHandler
import live.vitalist.poeziipentrucopii.features.poems.data.PoemRepository

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            val repository = remember {
                PoemRepository(AndroidFileHandler(filesDir))
            }
            LaunchedEffect(repository) {
                repository.loadFavorites()
            }
            MaterialTheme {
                AppRouter(repository = repository)
            }
        }
    }
}
