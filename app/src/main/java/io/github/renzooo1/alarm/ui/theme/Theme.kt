package io.github.renzooo1.alarm.ui.theme

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import io.github.renzooo1.alarm.R

private val Figtree = FontFamily(
    Font(R.font.figtree_regular, FontWeight.Normal),
    Font(R.font.figtree_medium, FontWeight.Medium),
    Font(R.font.figtree_semibold, FontWeight.SemiBold),
)

private fun style(size: Int, line: Int, weight: FontWeight, feature: String? = null) = TextStyle(
    fontFamily = Figtree,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = line.sp,
    fontFeatureSettings = feature,
)

// Tabular figures keep the clock from shifting when a digit changes
private const val TABULAR = "tnum"

private val typography = Typography(
    displayLarge = style(104, 120, FontWeight.Normal, TABULAR),
    displaySmall = style(44, 52, FontWeight.Normal, TABULAR),
    headlineMedium = style(30, 38, FontWeight.SemiBold),
    titleLarge = style(22, 28, FontWeight.SemiBold),
    titleMedium = style(18, 24, FontWeight.SemiBold),
    bodyLarge = style(16, 24, FontWeight.Medium),
    bodyMedium = style(14, 20, FontWeight.Normal, TABULAR),
    labelLarge = style(16, 22, FontWeight.Medium),
)

private val colors = darkColorScheme(
    primary = AlarmColors.Accent,
    onPrimary = AlarmColors.OnAccent,
    background = AlarmColors.Background,
    onBackground = AlarmColors.Text,
    surface = AlarmColors.Surface,
    onSurface = AlarmColors.Text,
    onSurfaceVariant = AlarmColors.TextQuiet,
    outline = AlarmColors.Line,
)

@Composable
fun AlarmTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = colors, typography = typography) {
        CompositionLocalProvider(LocalContentColor provides AlarmColors.Text, content = content)
    }
}
