package live.vitalist.poeziipentrucopii.features.poems.presentation.widgets

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import live.vitalist.poeziipentrucopii.R
import live.vitalist.poeziipentrucopii.ui.theme.AppColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PoemUnavailableScreen(onBack: () -> Unit) {
    Scaffold(
        containerColor = AppColors.DarkSurface,
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.poem_unavailable)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.back),
                        )
                    }
                },
            )
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = stringResource(R.string.poem_content_error))
        }
    }
}
