package git.artdeell.mojo.minx.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object MinxColors {
    val BackgroundDeep = Color(0xFF050812)
    val BackgroundMid = Color(0xFF0A1022)
    val GlassFill = Color(0x52121A30)
    val GlassFillStrong = Color(0xB80E162B)
    val GlassBorder = Color(0x4580BFFF)
    val GlassBorderSubtle = Color(0x28FFFFFF)
    val AccentCyan = Color(0xFF38BDF8)
    val AccentViolet = Color(0xFFA855F7)
    val AccentEmerald = Color(0xFF10B981)
    val AccentAmber = Color(0xFFF59E0B)
    val AccentDanger = Color(0xFFF43F5E)
    val TextPrimary = Color(0xFFF8FAFC)
    val TextSecondary = Color(0xFFA3B3CC)
    val TextMuted = Color(0xFF6B7D9B)
}

private val MinxDarkScheme = darkColorScheme(
    primary = MinxColors.AccentCyan,
    onPrimary = Color(0xFF02101A),
    secondary = MinxColors.AccentViolet,
    onSecondary = Color.White,
    tertiary = MinxColors.AccentEmerald,
    background = MinxColors.BackgroundDeep,
    onBackground = MinxColors.TextPrimary,
    surface = Color(0xFF0D1426),
    onSurface = MinxColors.TextPrimary,
    surfaceVariant = Color(0xFF16213C),
    onSurfaceVariant = MinxColors.TextSecondary,
    error = MinxColors.AccentDanger
)

@Composable
fun MinxTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MinxDarkScheme,
        content = content
    )
}
