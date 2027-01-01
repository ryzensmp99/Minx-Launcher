package git.artdeell.mojo.minx.ui

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlin.math.sin

@Composable
fun MinxParallaxBackground(
    parallaxEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var tiltX by remember { mutableFloatStateOf(0f) }
    var tiltY by remember { mutableFloatStateOf(0f) }

    DisposableEffect(parallaxEnabled, lifecycleOwner) {
        if (!parallaxEnabled) {
            tiltX = 0f
            tiltY = 0f
            onDispose { }
        } else {
            val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
            val accel = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    val targetX = (event.values[1] / 9.8f).coerceIn(-1f, 1f)
                    val targetY = (event.values[0] / 9.8f).coerceIn(-1f, 1f)
                    tiltX += (targetX - tiltX) * 0.10f
                    tiltY += (targetY - tiltY) * 0.10f
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            }

            val register = {
                if (accel != null) {
                    sensorManager.registerListener(listener, accel, SensorManager.SENSOR_DELAY_UI)
                }
            }
            val unregister = { sensorManager?.unregisterListener(listener) }

            val observer = LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_RESUME -> register()
                    Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> unregister()
                    else -> Unit
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            register()

            onDispose {
                lifecycleOwner.lifecycle.removeObserver(observer)
                unregister()
            }
        }
    }

    if (!parallaxEnabled) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(MinxColors.BackgroundDeep, MinxColors.BackgroundMid, MinxColors.BackgroundDeep)
                    )
                )
        )
        return
    }

    val transition = rememberInfiniteTransition(label = "minx_aurora")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 6.283185f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(MinxColors.BackgroundDeep)
    ) {
        val w = size.width
        val h = size.height
        val px = tiltX * 42f
        val py = tiltY * 32f

        // Base gradient sky
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF050812), Color(0xFF0B142C), Color(0xFF070B18)),
                start = Offset(0f, 0f),
                end = Offset(w, h)
            )
        )

        // Glowing cyan nebula (depth layer 1)
        val c1 = Offset(w * 0.22f + px * 0.9f + sin(phase) * 28f, h * 0.26f + py * 0.8f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x4038BDF8), Color(0x0038BDF8)),
                center = c1,
                radius = w * 0.45f
            ),
            radius = w * 0.45f,
            center = c1
        )

        // Glowing violet nebula (depth layer 2)
        val c2 = Offset(w * 0.80f - px * 1.1f, h * 0.68f - py * 0.9f + sin(phase + 2f) * 24f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x38A855F7), Color(0x00A855F7)),
                center = c2,
                radius = w * 0.48f
            ),
            radius = w * 0.48f,
            center = c2
        )

        // Subtle horizon grid lines reacting to tilt
        val gridAlpha = 0.08f
        val gridStep = 96f
        val startX = ((px * 0.5f) % gridStep)
        var x = startX
        while (x < w) {
            drawLine(
                color = Color(0xFF38BDF8).copy(alpha = gridAlpha),
                start = Offset(x, 0f),
                end = Offset(x, h),
                strokeWidth = 1f
            )
            x += gridStep
        }
        val startY = ((py * 0.5f) % gridStep)
        var y = startY
        while (y < h) {
            drawLine(
                color = Color(0xFF818CF8).copy(alpha = gridAlpha),
                start = Offset(0f, y),
                end = Offset(w, y),
                strokeWidth = 1f
            )
            y += gridStep
        }

        // Floating stars (depth layer 3)
        for (i in 0 until 26) {
            val depth = 0.35f + (i % 4) * 0.25f
            val sx = ((i * 197 % 1000) / 1000f) * w + px * depth
            val sy = ((i * 353 % 1000) / 1000f) * h + py * depth
            val r = 1.6f + (i % 3) * 1.1f
            val twinkle = 0.35f + 0.45f * kotlin.math.abs(sin(phase + i * 0.7f))
            drawCircle(
                color = (if (i % 3 == 0) Color(0xFF7DD3FC) else Color.White).copy(alpha = twinkle),
                radius = r,
                center = Offset(sx, sy)
            )
        }
    }
}
