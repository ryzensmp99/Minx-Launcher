package git.artdeell.mojo.minx.ui.components

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt

@Composable
fun ParallaxBackground() {
    val context = LocalContext.current
    var offsetX by remember { mutableStateOf(0f) }
    var offsetY by remember { mutableStateOf(0f) }

    DisposableEffect(Unit) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                event?.let {
                    offsetX = -it.values[0] * 5f
                    offsetY = it.values[1] * 5f
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        sensorManager.registerListener(listener, accelerometer, SensorManager.SENSOR_DELAY_UI)
        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF050505))) {
        // Layer 1 (Deep)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset { IntOffset((offsetX * 0.5f).roundToInt(), (offsetY * 0.5f).roundToInt()) }
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFF1A0033), Color.Transparent),
                        radius = 2000f
                    )
                )
        )
        // Layer 2 (Mid)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color(0xFF001A1A).copy(alpha = 0.3f))
                    )
                )
        )
    }
}