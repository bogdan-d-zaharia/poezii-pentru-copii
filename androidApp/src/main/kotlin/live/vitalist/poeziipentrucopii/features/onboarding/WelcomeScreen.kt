package live.vitalist.poeziipentrucopii.features.onboarding

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import live.vitalist.poeziipentrucopii.R
import live.vitalist.poeziipentrucopii.features.poems.data.PoemImages
import live.vitalist.poeziipentrucopii.features.poems.presentation.PoemImage
import live.vitalist.poeziipentrucopii.ui.theme.AppColors

private val DEMO_LINES = listOf(
    listOf(32.dp, 56.dp, 24.dp, 48.dp),
    listOf(24.dp, 40.dp, 64.dp, 32.dp),
    listOf(40.dp, 48.dp, 24.dp, 56.dp),
    listOf(48.dp, 32.dp, 56.dp),
)

@Composable
fun WelcomeScreen(
    onContinue: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.DarkSurface)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        MiniPoemDemo(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        )
        Spacer(modifier = Modifier.height(24.dp))
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(horizontal = 8.dp),
        ) {
            Text(
                text = stringResource(R.string.onboarding_welcome_title),
                style = MaterialTheme.typography.displayLarge,
                color = AppColors.DarkOnSurface,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(R.string.onboarding_welcome_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = AppColors.DarkOnSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onContinue,
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = AppColors.DarkPrimary,
                contentColor = AppColors.DarkOnPrimary,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
        ) {
            Text(
                text = stringResource(R.string.onboarding_welcome_cta),
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

@Composable
private fun MiniPoemDemo(modifier: Modifier = Modifier) {
    var activeLine by remember { mutableIntStateOf(1) }
    var activeWordCount by remember { mutableIntStateOf(0) }
    var isSpeaking by remember { mutableStateOf(true) }
    var isMicActive by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (true) {
            val words = DEMO_LINES[activeLine].size
            activeWordCount = 0
            isSpeaking = true
            isMicActive = false
            delay(200)
            for (w in 1..words) {
                activeWordCount = w
                delay(320)
            }
            delay(300)
            isSpeaking = false
            isMicActive = true
            delay(950)
            isMicActive = false
            activeLine = (activeLine + 1) % DEMO_LINES.size
            if (activeLine == 0) activeLine = 1
        }
    }

    val speakerAlpha by animateFloatAsState(if (isSpeaking) 1f else 0f, tween(250), label = "speaker")
    val micScale by animateFloatAsState(if (isMicActive) 1.06f else 1f, tween(150), label = "mic")

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(AppColors.DarkSurfaceContainerLow),
    ) {
        PoemImage(
            imageKey = PoemImages.CHILDREN_IN_WINTER_COATS,
            modifier = Modifier.alpha(0.45f),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to AppColors.DarkSurface.copy(alpha = 0.40f),
                        0.5f to AppColors.DarkSurface.copy(alpha = 0.75f),
                        1f to AppColors.DarkSurface.copy(alpha = 0.95f),
                    ),
                ),
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(AppColors.DarkSurfaceContainerHigh.copy(alpha = 0.8f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_arrow_back),
                        contentDescription = null,
                        tint = AppColors.DarkOnSurfaceVariant,
                        modifier = Modifier.size(15.dp),
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(
                        modifier = Modifier
                            .width(96.dp)
                            .height(10.dp)
                            .clip(CircleShape)
                            .background(AppColors.DarkOnSurface.copy(alpha = 0.4f)),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        DEMO_LINES.indices.forEach { idx ->
                            val color = when {
                                idx < activeLine -> AppColors.VerseRead
                                idx == activeLine -> AppColors.VerseActive
                                else -> AppColors.VerseUnread.copy(alpha = 0.4f)
                            }
                            Box(
                                modifier = Modifier
                                    .width(if (idx == activeLine) 12.dp else 6.dp)
                                    .height(6.dp)
                                    .clip(CircleShape)
                                    .background(color),
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.size(28.dp))
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                DEMO_LINES.forEachIndexed { lineIdx, widths ->
                    DemoLineRow(
                        widths = widths,
                        lineIdx = lineIdx,
                        activeLine = activeLine,
                        activeWordCount = activeWordCount,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .alpha(speakerAlpha)
                        .clip(CircleShape)
                        .background(AppColors.DarkSurfaceContainerHigh)
                        .border(1.dp, AppColors.Accent.copy(alpha = 0.6f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_volume_up),
                        contentDescription = null,
                        tint = AppColors.Accent,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(AppColors.DarkSurfaceContainerHigh)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(AppColors.DarkSurfaceContainerHighest),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_replay),
                            contentDescription = null,
                            tint = AppColors.DarkOnSurface,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .scale(micScale)
                            .clip(CircleShape)
                            .background(AppColors.DarkPrimary)
                            .then(
                                if (isMicActive) Modifier.border(2.dp, AppColors.Accent, CircleShape)
                                else Modifier
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_mic),
                            contentDescription = null,
                            tint = AppColors.DarkOnPrimary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Spacer(modifier = Modifier.size(40.dp))
            }
        }
    }
}

@Composable
private fun DemoLineRow(
    widths: List<Dp>,
    lineIdx: Int,
    activeLine: Int,
    activeWordCount: Int,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        widths.forEachIndexed { wordIdx, w ->
            val targetColor = when {
                lineIdx < activeLine -> AppColors.VerseRead
                lineIdx == activeLine && wordIdx < activeWordCount -> AppColors.VerseActive
                else -> AppColors.VerseUnread.copy(alpha = 0.5f)
            }
            val color by animateColorAsState(targetColor, tween(300), label = "word_bar")
            Box(
                modifier = Modifier
                    .width(w)
                    .height(12.dp)
                    .clip(CircleShape)
                    .background(color),
            )
        }
    }
}
