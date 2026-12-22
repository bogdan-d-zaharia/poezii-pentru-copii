package live.vitalist.poeziipentrucopii.features.poems.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import live.vitalist.poeziipentrucopii.R
import live.vitalist.poeziipentrucopii.features.poems.domain.PoemHeader
import live.vitalist.poeziipentrucopii.ui.theme.AppColors

@Composable
fun PoemCard(
    header: PoemHeader,
    highlighted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val containerColor = if (highlighted) {
        AppColors.DarkSurfaceContainer
    } else {
        AppColors.DarkSurfaceContainerLow
    }
    val playBgColor = if (highlighted) {
        AppColors.DarkPrimary
    } else {
        AppColors.DarkSurfaceContainerHighest
    }
    val playTintColor = if (highlighted) {
        AppColors.DarkOnPrimary
    } else {
        AppColors.DarkOnSurface
    }
    val shape = RoundedCornerShape(24.dp)

    Column(
        modifier = modifier
            .width(144.dp)
            .clip(shape)
            .background(containerColor)
            .then(
                if (highlighted) {
                    Modifier.border(1.dp, AppColors.DarkPrimary.copy(alpha = 0.4f), shape)
                } else {
                    Modifier
                },
            )
            .clickable(onClick = onClick)
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(16.dp)),
        ) {
            PoemImage(imageKey = header.imageSha256)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(4.dp)
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(playBgColor),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_play_arrow),
                    contentDescription = null,
                    tint = playTintColor,
                    modifier = Modifier.size(18.dp),
                )
            }
        }

        Column(
            modifier = Modifier.padding(start = 4.dp, end = 4.dp, bottom = 4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = header.title,
                style = MaterialTheme.typography.labelLarge,
                color = AppColors.DarkOnSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            val count = header.verseCount
            if (count != null) Text(
                text = if (count >= 20 && count % 100 !in 1..19) {
                    stringResource(R.string.verses_count_with_de, count)
                } else {
                    pluralStringResource(R.plurals.verses_count, count, count)
                },
                style = MaterialTheme.typography.labelSmall,
                color = AppColors.DarkOnSurfaceVariant,
            )
        }
    }
}
