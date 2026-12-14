package live.vitalist.poeziipentrucopii.features.poems.presentation.widgets

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.style.TextAlign
import live.vitalist.poeziipentrucopii.features.poems.domain.VerseState
import live.vitalist.poeziipentrucopii.ui.theme.AppColors

@Composable
internal fun VerseText(
    line: String,
    state: VerseState,
) {
    val baseStyle = MaterialTheme.typography.bodyLarge
    val targetColor = when (state) {
        VerseState.READ -> AppColors.VerseRead
        VerseState.ACTIVE -> AppColors.VerseActive
        VerseState.UNREAD -> AppColors.VerseUnread
    }
    val color by animateColorAsState(
        targetValue = targetColor,
        animationSpec = tween(durationMillis = 350),
        label = "verseColor",
    )
    val glowAlpha by animateFloatAsState(
        targetValue = if (state == VerseState.ACTIVE) 0.55f else 0f,
        animationSpec = tween(durationMillis = 350),
        label = "verseGlow",
    )
    val style = if (glowAlpha > 0f) {
        baseStyle.copy(shadow = Shadow(AppColors.Accent.copy(alpha = glowAlpha), blurRadius = 18f))
    } else {
        baseStyle
    }
    Text(
        text = line,
        style = style,
        color = color,
        textAlign = TextAlign.Center,
    )
}
