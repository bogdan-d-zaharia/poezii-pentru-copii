package live.vitalist.poeziipentrucopii.features.poems.presentation.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import live.vitalist.poeziipentrucopii.features.poems.domain.VerseState
import live.vitalist.poeziipentrucopii.features.poems.presentation.PoemImage
import live.vitalist.poeziipentrucopii.ui.theme.AppColors

@Composable
internal fun PracticeLayout(
    imageUrl: String?,
    verses: List<String>,
    verseState: (Int) -> VerseState,
    snackbar: SnackbarHostState,
    header: @Composable () -> Unit,
    controls: @Composable ColumnScope.() -> Unit,
    transcript: @Composable () -> Unit = {},
    debug: @Composable () -> Unit = {},
) {
    Scaffold(
        containerColor = AppColors.DarkSurface,
        snackbarHost = { SnackbarHost(hostState = snackbar) },
    ) { _ ->
        Box(modifier = Modifier.fillMaxSize()) {
            PoemImage(imageKey = imageUrl)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to AppColors.DarkSurface.copy(alpha = 0.45f),
                            0.5f to AppColors.DarkSurface.copy(alpha = 0.75f),
                            1f to AppColors.DarkSurface.copy(alpha = 0.90f),
                        ),
                    ),
            )

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                header()
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Column(
                        modifier = Modifier.widthIn(max = 448.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(24.dp),
                    ) {
                        verses.forEachIndexed { idx, line ->
                            VerseText(line = line, state = verseState(idx))
                        }
                        transcript()
                    }
                }
                controls()
            }
            debug()
        }
    }
}
