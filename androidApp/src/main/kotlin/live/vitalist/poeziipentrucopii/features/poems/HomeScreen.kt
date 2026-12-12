package live.vitalist.poeziipentrucopii.features.poems

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import live.vitalist.poeziipentrucopii.R
import live.vitalist.poeziipentrucopii.features.poems.data.PoemRepository
import live.vitalist.poeziipentrucopii.features.poems.domain.PoemHeader
import live.vitalist.poeziipentrucopii.features.poems.domain.Section
import live.vitalist.poeziipentrucopii.features.poems.presentation.FavoritePoemsSection
import live.vitalist.poeziipentrucopii.features.poems.presentation.PoemSection

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    repository: PoemRepository,
    onPoemTap: (PoemHeader) -> Unit,
) {
    val sectionIds = remember(repository) { repository.sectionsOrder }
    val favoriteIds by repository.favoriteIds.collectAsState()
    val favoriteSection by repository.favoriteSection.collectAsState(
        initial = Section(title = "", poems = emptyList()),
    )

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(text = stringResource(R.string.app_name)) })
        },
    ) { padding ->
        if (sectionIds.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center,
            ) {
                Text(text = stringResource(R.string.no_poems_available))
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
        ) {
            item(key = "favorite_poems") {
                FavoritePoemsSection(
                    section = favoriteSection,
                    favoriteIds = favoriteIds,
                    onPoemTap = onPoemTap,
                )
            }
            items(
                items = sectionIds,
                key = { it },
            ) { sectionId ->
                val section = remember(sectionId) { repository.getSection(sectionId) }
                PoemSection(
                    section = section,
                    favoriteIds = favoriteIds,
                    onPoemTap = onPoemTap,
                )
            }
        }
    }
}
