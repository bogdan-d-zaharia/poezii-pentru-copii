package live.vitalist.poeziipentrucopii.features.poems.presentation

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import live.vitalist.poeziipentrucopii.R
import live.vitalist.poeziipentrucopii.features.poems.presentation.widgets.VerseCountSelector
import live.vitalist.poeziipentrucopii.ui.theme.AppColors

@Composable
fun VerseProgressDots(
    totalVerses: Int,
    activeIndex: Int,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        for (idx in 0 until totalVerses) {
            val color = when {
                idx < activeIndex -> AppColors.VerseRead
                idx == activeIndex -> AppColors.VerseActive
                else -> AppColors.VerseUnread.copy(alpha = 0.5f)
            }
            Box(
                modifier = Modifier
                    .width(if (idx == activeIndex) 16.dp else 8.dp)
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(color),
            )
        }
    }
}

@Composable
fun PoemPracticeDock(
    hintText: String,
    isSpeaking: Boolean,
    isListening: Boolean,
    selectedVerseCount: Int,
    onSelectVerseCount: (Int) -> Unit,
    onRepeat: (() -> Unit)?,
    onMicClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val speakerAlpha by animateFloatAsState(
        targetValue = if (isSpeaking) 1f else 0f,
        animationSpec = tween(250),
        label = "speaker_alpha",
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = hintText,
            style = MaterialTheme.typography.labelSmall,
            color = AppColors.DarkOnSurfaceVariant,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .alpha(speakerAlpha)
                    .clip(CircleShape)
                    .background(AppColors.DarkSurfaceContainerHigh)
                    .border(2.dp, AppColors.Accent.copy(alpha = 0.6f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_volume_up),
                    contentDescription = null,
                    tint = AppColors.Accent,
                    modifier = Modifier.size(26.dp),
                )
            }

            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(AppColors.DarkSurfaceContainerHigh)
                    .padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (onRepeat != null) IconButton(
                    onClick = onRepeat,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(AppColors.DarkSurfaceContainerHighest),
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_replay),
                        contentDescription = stringResource(R.string.repeat_verse),
                        tint = AppColors.DarkOnSurface,
                        modifier = Modifier.size(26.dp),
                    )
                }

                IconButton(
                    onClick = onMicClick,
                    enabled = !isListening,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(AppColors.DarkPrimary)
                        .then(
                            if (isListening) Modifier.border(3.dp, AppColors.Accent, CircleShape)
                            else Modifier
                        ),
                ) {
                    Icon(
                        painter = painterResource(
                            id = if (isListening) R.drawable.ic_graphic_eq else R.drawable.ic_mic,
                        ),
                        contentDescription = stringResource(R.string.speak_verse),
                        tint = AppColors.DarkOnPrimary,
                        modifier = Modifier.size(30.dp),
                    )
                }
            }

            VerseCountSelector(
                selectedCount = selectedVerseCount,
                onSelectCount = onSelectVerseCount,
            )
        }
    }
}
