package live.vitalist.poeziipentrucopii.features.poems.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import live.vitalist.poeziipentrucopii.features.poems.domain.PoemHeader
import live.vitalist.poeziipentrucopii.features.poems.domain.Section

@Composable
fun FavoritePoemsSection(
    section: Section,
    verseCountFor: (String) -> Int,
    onPoemTap: (PoemHeader) -> Unit,
    modifier: Modifier = Modifier,
) {
    PoemSection(
        section = section,
        highlighted = true,
        verseCountFor = verseCountFor,
        onPoemTap = onPoemTap,
        modifier = modifier,
    )
}
