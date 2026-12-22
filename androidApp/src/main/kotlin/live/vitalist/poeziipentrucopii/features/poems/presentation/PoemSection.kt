package live.vitalist.poeziipentrucopii.features.poems.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import live.vitalist.poeziipentrucopii.R
import live.vitalist.poeziipentrucopii.features.poems.domain.PoemHeader
import live.vitalist.poeziipentrucopii.features.poems.domain.Section
import live.vitalist.poeziipentrucopii.ui.theme.AppColors

@Composable
fun PoemSection(
    section: Section,
    highlighted: Boolean = false,
    onPoemTap: (PoemHeader) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (section.poems.isEmpty()) return

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = section.title,
                style = MaterialTheme.typography.titleLarge,
                color = AppColors.DarkOnSurface,
            )
            val count = section.poems.size
            Text(
                text = if (count >= 20 && count % 100 !in 1..19) {
                    stringResource(R.string.poems_count_with_de, count)
                } else {
                    pluralStringResource(R.plurals.poems_count, count, count)
                },
                style = MaterialTheme.typography.labelSmall,
                color = AppColors.DarkOnSurfaceVariant,
            )
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            items(
                items = section.poems,
                key = { it.poemId },
            ) { header ->
                PoemCard(
                    header = header,
                    highlighted = highlighted,
                    onClick = { onPoemTap(header) },
                )
            }
        }
    }
}
