package live.vitalist.poeziipentrucopii.features.poems.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import live.vitalist.poeziipentrucopii.features.poems.domain.PoemHeader

@Composable
fun PoemCover(
    header: PoemHeader,
    expanded: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val shape = if (expanded) {
        RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
    } else {
        RoundedCornerShape(14.dp)
    }
    val padding = if (expanded) 24.dp else 8.dp
    val titleStyle = if (expanded) {
        MaterialTheme.typography.headlineMedium.copy(
            color = Color.White,
            fontWeight = FontWeight.Bold,
        )
    } else {
        MaterialTheme.typography.bodyMedium.copy(
            color = Color.White,
            fontSize = 13.sp,
            lineHeight = 15.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
    val authorStyle = if (expanded) {
        MaterialTheme.typography.bodyMedium.copy(color = Color.White)
    } else {
        MaterialTheme.typography.labelSmall.copy(
            color = Color(0xE6FFFFFF),
            fontSize = 10.sp,
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(shape),
    ) {
        PoemImage(imageKey = header.imageSha256)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.25f to Color.Transparent,
                        1f to Color(0xBF000000),
                    ),
                ),
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(padding),
        ) {
            Text(
                text = header.title,
                style = titleStyle,
                maxLines = if (expanded) 3 else 2,
                overflow = TextOverflow.Ellipsis,
            )
            val author = header.author?.trim()
            if (!author.isNullOrEmpty()) {
                Text(
                    text = author,
                    style = authorStyle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
        }
    }
}
