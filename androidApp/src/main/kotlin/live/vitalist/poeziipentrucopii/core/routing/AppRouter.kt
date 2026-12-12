package live.vitalist.poeziipentrucopii.core.routing

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import live.vitalist.poeziipentrucopii.features.poems.HomeScreen
import live.vitalist.poeziipentrucopii.features.poems.data.PoemRepository
import live.vitalist.poeziipentrucopii.features.poems.presentation.PoemScreen

@Composable
fun AppRouter(
    repository: PoemRepository,
) {
    var currentRoute by remember { mutableStateOf<AppRoute>(AppRoute.Home) }

    BackHandler(enabled = currentRoute != AppRoute.Home) {
        currentRoute = AppRoute.Home
    }

    Crossfade(targetState = currentRoute, label = "app_route") { route ->
        when (route) {
            AppRoute.Home -> HomeScreen(
                repository = repository,
                onPoemTap = { header -> currentRoute = AppRoute.Poem(header.poemId) },
            )
            is AppRoute.Poem -> PoemScreen(
                poemId = route.poemId,
                repository = repository,
                onBack = { currentRoute = AppRoute.Home },
            )
        }
    }
}
