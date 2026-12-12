package live.vitalist.poeziipentrucopii.features.poems

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import live.vitalist.poeziipentrucopii.R
import live.vitalist.poeziipentrucopii.features.poems.data.PoemRepository
import live.vitalist.poeziipentrucopii.features.poems.domain.PoemHeader
import live.vitalist.poeziipentrucopii.features.poems.domain.Section
import live.vitalist.poeziipentrucopii.features.poems.presentation.FavoritePoemsSection
import live.vitalist.poeziipentrucopii.features.poems.presentation.PoemSection
import live.vitalist.poeziipentrucopii.ui.theme.AppColors

@Composable
fun HomeScreen(
    repository: PoemRepository,
    onPoemTap: (PoemHeader) -> Unit,
    onAudioGuideTap: () -> Unit = {},
) {
    val sectionIds = remember(repository) { repository.sectionsOrder }
    val favoriteSection by repository.favoriteSection.collectAsState(
        initial = Section(title = "", poems = emptyList()),
    )

    val verseCountFor: (String) -> Int = remember(repository) {
        { poemId ->
            runCatching {
                repository.getContent(poemId).poem
                    .lines()
                    .count { it.isNotBlank() }
            }.getOrDefault(0)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.DarkSurface)
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.home_greeting),
                    style = MaterialTheme.typography.labelSmall,
                    color = AppColors.Accent,
                )
                Text(
                    text = stringResource(R.string.home_title),
                    style = MaterialTheme.typography.displayLarge,
                    color = AppColors.DarkOnSurface,
                )
            }

            IconButton(
                onClick = onAudioGuideTap,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(AppColors.DarkSurfaceContainerHigh),
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_volume_up),
                    contentDescription = stringResource(R.string.home_listen_guide),
                    tint = AppColors.DarkOnSurface,
                    modifier = Modifier.size(24.dp),
                )
            }
        }

        if (sectionIds.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.no_poems_available),
                    style = MaterialTheme.typography.bodyMedium,
                    color = AppColors.DarkOnSurfaceVariant,
                )
            }
            return
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(24.dp),
            contentPadding = PaddingValues(bottom = 32.dp),
        ) {
            item(key = "favorite_poems") {
                FavoritePoemsSection(
                    section = favoriteSection,
                    verseCountFor = verseCountFor,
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
                    verseCountFor = verseCountFor,
                    onPoemTap = onPoemTap,
                )
            }
        }
    }
}
