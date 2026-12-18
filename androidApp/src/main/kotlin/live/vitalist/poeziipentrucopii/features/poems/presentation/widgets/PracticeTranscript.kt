package live.vitalist.poeziipentrucopii.features.poems.presentation.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import live.vitalist.poeziipentrucopii.ui.theme.AppColors

@Composable
internal fun ColumnScope.DebugMic(text: String) {
    if (text.isBlank()) return
    Text(
        text = "DEBUG MIC: $text",
        style = MaterialTheme.typography.labelSmall,
        color = AppColors.Accent,
        modifier = Modifier
            .align(Alignment.CenterHorizontally)
            .padding(horizontal = 24.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(AppColors.DarkSurfaceContainerHigh.copy(alpha = 0.85f))
            .padding(horizontal = 12.dp, vertical = 6.dp),
    )
}

@Composable
internal fun DebugTranscript(heard: Map<Int, String>, groupCount: Int) {
    if (heard.isEmpty()) return
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(AppColors.DarkSurfaceContainerHigh.copy(alpha = 0.9f))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = "DEBUG TRANSCRIPT",
            style = MaterialTheme.typography.labelSmall,
            color = AppColors.Accent,
        )
        repeat(groupCount) { idx ->
            val spoken = heard[idx] ?: "-"
            Text(
                text = "${idx + 1}. $spoken",
                style = MaterialTheme.typography.bodySmall,
                color = AppColors.DarkOnSurface,
            )
        }
    }
}
