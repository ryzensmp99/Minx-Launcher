package git.artdeell.mojo.minx.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import git.artdeell.mojo.minx.ui.parallax.rememberParallaxOffset

object MinxPalette {
    val BgDeep = Color(0xFF060913)
    val BgSecondary = Color(0xFF0C1222)
    val GlassSurface = Color(0x66121C33)
    val GlassSurfaceElevated = Color(0x881A2744)
    val GlassBorder = Color(0x557CE8FF)
    val GlassBorderSubtle = Color(0x2EFFFFFF)
    val AccentCyan = Color(0xFF38E8FF)
    val AccentViolet = Color(0xFF8B5CF6)
    val AccentEmerald = Color(0xFF22C55E)
    val AccentAmber = Color(0xFFF59E0B)
    val Danger = Color(0xFFEF4444)
    val TextPrimary = Color(0xFFF4F7FF)
    val TextSecondary = Color(0xFFA6B4D0)
}

private val MinxDarkScheme = darkColorScheme(
    primary = MinxPalette.AccentCyan,
    onPrimary = Color(0xFF041018),
    secondary = MinxPalette.AccentViolet,
    onSecondary = Color.White,
    background = MinxPalette.BgDeep,
    onBackground = MinxPalette.TextPrimary,
    surface = MinxPalette.BgSecondary,
    onSurface = MinxPalette.TextPrimary,
    error = MinxPalette.Danger
)

@Composable
fun MinxTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MinxDarkScheme,
        content = content
    )
}

@Composable
fun MinxGlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    backgroundColor: Color = MinxPalette.GlassSurface,
    borderColor: Color = MinxPalette.GlassBorder,
    borderWidth: Dp = 1.dp,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        backgroundColor.copy(alpha = (backgroundColor.alpha + 0.08f).coerceAtMost(0.95f)),
                        backgroundColor
                    )
                )
            )
            .border(BorderStroke(borderWidth, borderColor), shape),
        content = content
    )
}

@Composable
fun MinxGlassPill(
    modifier: Modifier = Modifier,
    borderColor: Color = MinxPalette.GlassBorderSubtle,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(999.dp)
    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier,
            shape = shape,
            color = MinxPalette.GlassSurfaceElevated,
            border = BorderStroke(1.dp, borderColor),
            content = content
        )
    } else {
        Surface(
            modifier = modifier,
            shape = shape,
            color = MinxPalette.GlassSurfaceElevated,
            border = BorderStroke(1.dp, borderColor),
            content = content
        )
    }
}

@Composable
fun MinxParallaxBackground(
    parallaxEnabled: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val tilt = rememberParallaxOffset(enabled = parallaxEnabled)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MinxPalette.BgDeep,
                        Color(0xFF0A1124),
                        MinxPalette.BgSecondary
                    )
                )
            )
    ) {
        if (parallaxEnabled) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val shiftX = tilt.value.x * 48f
                val shiftY = tilt.value.y * 48f

                val cyanCenter = Offset(size.width * 0.22f + shiftX, size.height * 0.24f + shiftY)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x4438E8FF), Color.Transparent),
                        center = cyanCenter,
                        radius = size.maxDimension * 0.55f
                    ),
                    center = cyanCenter,
                    radius = size.maxDimension * 0.55f
                )

                val violetCenter = Offset(size.width * 0.78f - shiftX, size.height * 0.72f - shiftY)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x448B5CF6), Color.Transparent),
                        center = violetCenter,
                        radius = size.maxDimension * 0.60f
                    ),
                    center = violetCenter,
                    radius = size.maxDimension * 0.60f
                )

                val gridStep = (size.maxDimension / 14f).coerceAtLeast(48f)
                var x = (shiftX * 0.25f) % gridStep
                while (x < size.width) {
                    drawLine(
                        color = Color(0x0D7CE8FF),
                        start = Offset(x, 0f),
                        end = Offset(x, size.height),
                        strokeWidth = 1f
                    )
                    x += gridStep
                }
                var y = (shiftY * 0.25f) % gridStep
                while (y < size.height) {
                    drawLine(
                        color = Color(0x0D7CE8FF),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1f
                    )
                    y += gridStep
                }
            }
        }

        content()
    }
}
