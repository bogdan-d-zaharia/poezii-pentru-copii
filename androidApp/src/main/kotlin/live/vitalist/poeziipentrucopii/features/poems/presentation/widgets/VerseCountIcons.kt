package live.vitalist.poeziipentrucopii.features.poems.presentation.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import live.vitalist.poeziipentrucopii.ui.theme.AppColors

@Composable
internal fun VerseCountBarsIcon(count: Int, color: Color) {
    val barHeight = if (count == 4) 4.dp else 6.dp
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        repeat(count) {
            Box(
                modifier = Modifier
                    .width(20.dp)
                    .height(barHeight)
                    .clip(CircleShape)
                    .background(color),
            )
        }
    }
}

@Composable
internal fun CloseBarsIcon() {
    Box(modifier = Modifier.size(20.dp), contentAlignment = Alignment.Center) {
        listOf(45f, -45f).forEach { angle ->
            Box(
                modifier = Modifier
                    .width(20.dp)
                    .height(5.dp)
                    .rotate(angle)
                    .clip(CircleShape)
                    .background(AppColors.DarkOnSurface),
            )
        }
    }
}
