package live.vitalist.poeziipentrucopii.features.poems.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import live.vitalist.poeziipentrucopii.R
import live.vitalist.poeziipentrucopii.features.poems.data.PoemRepository
import live.vitalist.poeziipentrucopii.features.poems.domain.PoemDetail
import live.vitalist.poeziipentrucopii.features.poems.presentation.widgets.PoemUnavailableScreen
import live.vitalist.poeziipentrucopii.ui.theme.AppColors

@Composable
fun PoemScreen(
    poemId: String,
    repository: PoemRepository,
    onBack: () -> Unit,
) {
    var detail by remember(poemId) { mutableStateOf<PoemDetail?>(null) }
    var isLoading by remember(poemId) { mutableStateOf(true) }

    LaunchedEffect(poemId) {
        isLoading = true
        detail = try {
            repository.getPoemDetail(poemId)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
        isLoading = false
    }

    if (isLoading) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(AppColors.DarkSurface),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator(color = AppColors.Accent)
        }
        return
    }

    val loaded = detail
    if (loaded == null) {
        PoemUnavailableScreen(onBack = onBack)
        return
    }

    val snackbar = remember { SnackbarHostState() }
    val favorites by repository.favoriteIds.collectAsState()
    val scope = rememberCoroutineScope()
    val error = stringResource(R.string.favorites_save_error)
    val favorite = poemId in favorites

    key(poemId) {
        PoemPractice(
            detail = loaded,
            repository = repository,
            snackbar = snackbar,
            isFavorite = favorite,
            onBack = onBack,
            onFavorite = {
                scope.launch {
                    try {
                        if (favorite) repository.removeFavorite(poemId)
                        else repository.addFavorite(poemId)
                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: Exception) {
                        snackbar.showSnackbar(error)
                    }
                }
            },
        )
    }
}
