package live.vitalist.poeziipentrucopii.core.routing

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import live.vitalist.poeziipentrucopii.features.onboarding.ParentsPaywallScreen
import live.vitalist.poeziipentrucopii.features.onboarding.WelcomeScreen
import live.vitalist.poeziipentrucopii.features.poems.HomeScreen
import live.vitalist.poeziipentrucopii.features.poems.data.PoemRepository
import live.vitalist.poeziipentrucopii.features.poems.presentation.PoemScreen

@Composable
fun AppRouter(
    repository: PoemRepository,
    startRoute: AppRoute = AppRoute.OnboardingWelcome,
) {
    var currentRoute by remember { mutableStateOf(startRoute) }

    BackHandler(enabled = currentRoute != AppRoute.OnboardingWelcome && currentRoute != AppRoute.Home) {
        currentRoute = when (currentRoute) {
            AppRoute.OnboardingPaywall -> AppRoute.OnboardingWelcome
            is AppRoute.Poem -> AppRoute.Home
            else -> AppRoute.Home
        }
    }

    Crossfade(targetState = currentRoute, label = "app_route") { route ->
        when (route) {
            AppRoute.OnboardingWelcome -> WelcomeScreen(
                onContinue = { currentRoute = AppRoute.OnboardingPaywall },
            )
            AppRoute.OnboardingPaywall -> ParentsPaywallScreen(
                onBack = { currentRoute = AppRoute.OnboardingWelcome },
                onContinue = { currentRoute = AppRoute.Home },
            )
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
