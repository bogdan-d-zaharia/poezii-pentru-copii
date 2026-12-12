package live.vitalist.poeziipentrucopii.core.routing

sealed interface AppRoute {
    data object Home : AppRoute
    data class Poem(val poemId: String) : AppRoute
}
