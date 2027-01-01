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
import kotlin.math.sin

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
                    listOf(Color(0xFF040711), Color(0xFF0B1328), Color(0xFF060913))
                )
            )
    ) {
        if (parallaxEnabled) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val ox = tilt.value.x
                val oy = tilt.value.y

                // Distant cyan orb
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x4438E8FF), Color.Transparent),
                        center = Offset(size.width * 0.22f + ox * 42f, size.height * 0.26f + oy * 30f),
                        radius = size.minDimension * 0.52f
                    ),
                    center = Offset(size.width * 0.22f + ox * 42f, size.height * 0.26f + oy * 30f),
                    radius = size.minDimension * 0.52f
                )

                // Secondary violet nebula orb
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x448B5CF6), Color.Transparent),
                        center = Offset(size.width * 0.80f - ox * 56f, size.height * 0.72f - oy * 40f),
                        radius = size.minDimension * 0.58f
                    ),
                    center = Offset(size.width * 0.80f - ox * 56f, size.height * 0.72f - oy * 40f),
                    radius = size.minDimension * 0.58f
                )

                // Subtle parallax grid lines
                val spacing = 90f
                val shiftX = ox * 24f
                val shiftY = oy * 24f
                var x = -spacing
                while (x < size.width + spacing) {
                    drawLine(
                        color = Color(0x1438E8FF),
                        start = Offset(x + shiftX, 0f),
                        end = Offset(x + shiftX, size.height),
                        strokeWidth = 1f
                    )
                    x += spacing
                }
                var y = -spacing
                while (y < size.height + spacing) {
                    drawLine(
                        color = Color(0x128B5CF6),
                        start = Offset(0f, y + shiftY),
                        end = Offset(size.width, y + shiftY),
                        strokeWidth = 1f
                    )
                    y += spacing
                }

                // Depth starfield particles
                for (i in 0 until 32) {
                    val px = ((i * 73) % 100) / 100f * size.width
                    val py = ((i * 41 + 17) % 100) / 100f * size.height
                    val depth = (i % 3 + 1) * 14f
                    val alpha = 0.25f + (sin(i * 1.7f) + 1f) * 0.22f
                    drawCircle(
                        color = if (i % 2 == 0) MinxPalette.AccentCyan.copy(alpha = alpha) else MinxPalette.TextPrimary.copy(alpha = alpha * 0.8f),
                        radius = (i % 3 + 1.5f),
                        center = Offset(px + ox * depth, py + oy * depth)
                    )
                }
            }
        }
        content()
    }
}
