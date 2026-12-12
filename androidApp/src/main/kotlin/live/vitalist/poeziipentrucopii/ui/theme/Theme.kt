package live.vitalist.poeziipentrucopii.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object AppColors {
    val Accent = Color(0xFFFFF3A1)
    val VerseRead = Color(0xFFFFFFFF)
    val VerseActive = Color(0xFFFFF3A1)
    val VerseUnread = Color(0xFF8A7FA0)
    val AudienceParents = Color(0xFF5EA8FF)
    val AudienceKids = Color(0xFFFF9F43)

    val DarkPrimary = Color(0xFFFFB4A9)
    val DarkOnPrimary = Color(0xFF61120C)
    val DarkSecondary = Color(0xFFF8B7AD)
    val DarkTertiary = Color(0xFF58DCB6)

    val DarkSurface = Color(0xFF171024)
    val DarkSurfaceContainerLow = Color(0xFF1F182C)
    val DarkSurfaceContainer = Color(0xFF231C31)
    val DarkSurfaceContainerHigh = Color(0xFF2E263C)
    val DarkSurfaceContainerHighest = Color(0xFF393147)
    val DarkSurfaceBright = Color(0xFF3D354B)

    val DarkOnSurface = Color(0xFFEADDFA)
    val DarkOnSurfaceVariant = Color(0xFFDCC0BC)
    val DarkOutlineVariant = Color(0xFF56423F)
}

private val StitchDarkColorScheme = darkColorScheme(
    primary = AppColors.DarkPrimary,
    onPrimary = AppColors.DarkOnPrimary,
    secondary = AppColors.DarkSecondary,
    tertiary = AppColors.DarkTertiary,
    background = AppColors.DarkSurface,
    onBackground = AppColors.DarkOnSurface,
    surface = AppColors.DarkSurface,
    onSurface = AppColors.DarkOnSurface,
    surfaceVariant = AppColors.DarkSurfaceContainerHigh,
    onSurfaceVariant = AppColors.DarkOnSurfaceVariant,
    surfaceContainerLow = AppColors.DarkSurfaceContainerLow,
    surfaceContainer = AppColors.DarkSurfaceContainer,
    surfaceContainerHigh = AppColors.DarkSurfaceContainerHigh,
    surfaceContainerHighest = AppColors.DarkSurfaceContainerHighest,
    outlineVariant = AppColors.DarkOutlineVariant,
)

private val StitchTypography = Typography(
    displayLarge = TextStyle(fontSize = 30.sp, lineHeight = 36.sp, fontWeight = FontWeight.Normal),
    headlineLarge = TextStyle(fontSize = 26.sp, lineHeight = 32.sp, fontWeight = FontWeight.Normal),
    titleLarge = TextStyle(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.Medium),
    bodyLarge = TextStyle(fontSize = 24.sp, lineHeight = 36.sp, fontWeight = FontWeight.Medium),
    bodyMedium = TextStyle(fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.Normal),
    labelLarge = TextStyle(fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold),
    labelSmall = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium),
)

@Composable
fun PoeziiTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = StitchDarkColorScheme,
        typography = StitchTypography,
        content = content,
    )
}
