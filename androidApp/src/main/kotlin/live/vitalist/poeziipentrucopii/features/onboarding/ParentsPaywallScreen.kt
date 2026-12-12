package live.vitalist.poeziipentrucopii.features.onboarding

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import live.vitalist.poeziipentrucopii.R
import live.vitalist.poeziipentrucopii.ui.theme.AppColors

@Composable
fun ParentsPaywallScreen(
    onBack: () -> Unit,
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
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(AppColors.DarkSurfaceContainerHigh),
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_arrow_back),
                        contentDescription = stringResource(R.string.back),
                        tint = AppColors.DarkOnSurface,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(AppColors.DarkOnSurface.copy(alpha = 0.3f)),
                    )
                    Box(
                        modifier = Modifier
                            .width(20.dp)
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(AppColors.AudienceParents),
                    )
                }
                Spacer(modifier = Modifier.size(48.dp))
            }
            ParentsAudienceBadge()
        }

        Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(R.string.onboarding_paywall_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = AppColors.DarkOnSurface,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = stringResource(R.string.onboarding_paywall_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = AppColors.DarkOnSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(AppColors.DarkSurfaceContainer)
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(AppColors.AudienceParents.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_workspace_premium),
                                contentDescription = null,
                                tint = AppColors.AudienceParents,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                        Column {
                            Text(
                                text = stringResource(R.string.paywall_plan_name),
                                style = MaterialTheme.typography.titleMedium,
                                color = AppColors.DarkOnSurface,
                            )
                            Text(
                                text = stringResource(R.string.paywall_plan_trial),
                                style = MaterialTheme.typography.labelSmall,
                                color = AppColors.DarkOnSurfaceVariant,
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(AppColors.DarkSurfaceContainerHighest)
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.paywall_plan_price),
                            style = MaterialTheme.typography.labelLarge,
                            color = AppColors.Accent,
                        )
                    }
                }

                HorizontalDivider(color = AppColors.DarkOutlineVariant.copy(alpha = 0.4f))

                BenefitRow(
                    iconRes = R.drawable.ic_record_voice_over,
                    iconTint = AppColors.Accent,
                    text = stringResource(R.string.paywall_benefit_voice),
                )
                BenefitRow(
                    iconRes = R.drawable.ic_auto_stories,
                    iconTint = AppColors.DarkPrimary,
                    text = stringResource(R.string.paywall_benefit_catalog),
                )
                BenefitRow(
                    iconRes = R.drawable.ic_verified_user,
                    iconTint = AppColors.AudienceParents,
                    text = stringResource(R.string.paywall_benefit_safe),
                )
            }
        }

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
                text = stringResource(R.string.onboarding_paywall_cta),
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

@Composable
private fun ParentsAudienceBadge() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(modifier = Modifier.size(88.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 3.5.dp.toPx()
                drawArc(
                    color = AppColors.AudienceParents,
                    startAngle = 140f,
                    sweepAngle = 260f,
                    useCenter = false,
                    topLeft = Offset(strokeWidth, strokeWidth),
                    size = Size(size.width - strokeWidth * 2, size.height - strokeWidth * 2),
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                )
                val headRadius = size.minDimension * 0.08f
                drawCircle(
                    color = AppColors.AudienceParents,
                    radius = headRadius,
                    center = Offset(size.width * 0.37f, size.height * 0.40f),
                )
                drawCircle(
                    color = AppColors.AudienceParents,
                    radius = headRadius * 0.9f,
                    center = Offset(size.width * 0.63f, size.height * 0.41f),
                )
                drawArc(
                    color = AppColors.AudienceParents,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(size.width * 0.23f, size.height * 0.50f),
                    size = Size(size.width * 0.28f, size.height * 0.28f),
                )
                drawArc(
                    color = AppColors.AudienceParents,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(size.width * 0.49f, size.height * 0.52f),
                    size = Size(size.width * 0.28f, size.height * 0.26f),
                )
            }
        }
        Text(
            text = stringResource(R.string.onboarding_parents_badge),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = AppColors.AudienceParents,
        )
    }
}

@Composable
private fun BenefitRow(
    @DrawableRes iconRes: Int,
    iconTint: Color,
    text: String,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(AppColors.DarkSurfaceContainerHigh),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp),
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = AppColors.DarkOnSurface,
        )
    }
}
