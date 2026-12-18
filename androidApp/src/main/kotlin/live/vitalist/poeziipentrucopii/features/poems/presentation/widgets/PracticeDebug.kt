package live.vitalist.poeziipentrucopii.features.poems.presentation.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import live.vitalist.poeziipentrucopii.features.poems.presentation.controllers.PracticeState
import live.vitalist.poeziipentrucopii.ui.theme.AppColors

@Composable
internal fun PracticeDebug(
    state: PracticeState,
    onStep: (Int) -> Unit,
) {
    Box(Modifier.fillMaxSize().padding(end = 8.dp, bottom = 148.dp, top = 120.dp)) {
        DebugStepButtons(
            canPrev = state.index > 0,
            canNext = !state.finished,
            onPrev = { onStep(-1) },
            onNext = { onStep(1) },
            modifier = Modifier.align(Alignment.CenterEnd),
        )
    }
}

@Composable
private fun DebugStepButtons(
    canPrev: Boolean,
    canNext: Boolean,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.End,
    ) {
        IconButton(
            onClick = onPrev,
            enabled = canPrev,
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(AppColors.DarkSurfaceContainerHigh.copy(alpha = 0.85f)),
        ) {
            Text(
                text = "Prev",
                style = MaterialTheme.typography.labelSmall,
                color = if (canPrev) AppColors.Accent else AppColors.VerseUnread,
            )
        }
        IconButton(
            onClick = onNext,
            enabled = canNext,
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(AppColors.DarkSurfaceContainerHigh.copy(alpha = 0.85f)),
        ) {
            Text(
                text = "Next",
                style = MaterialTheme.typography.labelSmall,
                color = if (canNext) AppColors.Accent else AppColors.VerseUnread,
            )
        }
    }
}
