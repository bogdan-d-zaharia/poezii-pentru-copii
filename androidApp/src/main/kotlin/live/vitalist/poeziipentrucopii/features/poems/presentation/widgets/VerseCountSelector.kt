package live.vitalist.poeziipentrucopii.features.poems.presentation.widgets

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import live.vitalist.poeziipentrucopii.ui.theme.AppColors

@Composable
fun VerseCountSelector(
    selectedCount: Int,
    onSelectCount: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    var menuOpen by remember { mutableStateOf(false) }
    val menuVisibleState = remember { MutableTransitionState(false) }
    LaunchedEffect(menuOpen) {
        menuVisibleState.targetState = menuOpen
    }

    val popupOffsetY = -with(LocalDensity.current) { 80.dp.roundToPx() }
    val barsAlpha by animateFloatAsState(if (menuOpen) 0f else 1f, tween(120), label = "barsAlpha")
    val barsScale by animateFloatAsState(if (menuOpen) 0.75f else 1f, tween(120), label = "barsScale")
    val closeAlpha by animateFloatAsState(if (menuOpen) 1f else 0f, tween(120), label = "closeAlpha")
    val closeScale by animateFloatAsState(if (menuOpen) 1f else 0.75f, tween(120), label = "closeScale")
    val closeRot by animateFloatAsState(if (menuOpen) 0f else 45f, tween(120), label = "closeRot")

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        if (menuVisibleState.currentState || menuVisibleState.targetState) {
            Popup(
                alignment = Alignment.BottomEnd,
                offset = IntOffset(0, popupOffsetY),
                properties = PopupProperties(focusable = false),
            ) {
                AnimatedVisibility(
                    visibleState = menuVisibleState,
                    enter = fadeIn(tween(250)) +
                        scaleIn(tween(250), initialScale = 0.95f) +
                        slideInVertically(tween(250)) { it / 4 },
                    exit = fadeOut(tween(200)) +
                        scaleOut(tween(200), targetScale = 0.95f) +
                        slideOutVertically(tween(200)) { it / 4 },
                ) {
                    Column(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(AppColors.DarkSurfaceContainerHigh)
                            .padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        listOf(4, 2, 1).forEach { option ->
                            val isSelected = option == selectedCount
                            IconButton(
                                onClick = {
                                    onSelectCount(option)
                                    menuOpen = false
                                },
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(AppColors.DarkSurfaceContainerHighest),
                            ) {
                                VerseCountBarsIcon(
                                    count = option,
                                    color = if (isSelected) AppColors.Accent else AppColors.VerseRead,
                                )
                            }
                        }
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(AppColors.DarkSurfaceContainerHigh)
                .padding(8.dp),
        ) {
            IconButton(
                onClick = { menuOpen = !menuOpen },
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(AppColors.DarkSurfaceContainerHighest),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Box(modifier = Modifier.alpha(barsAlpha).scale(barsScale)) {
                        VerseCountBarsIcon(count = selectedCount, color = AppColors.Accent)
                    }
                    Box(modifier = Modifier.alpha(closeAlpha).scale(closeScale).rotate(closeRot)) {
                        CloseBarsIcon()
                    }
                }
            }
        }
    }
}
