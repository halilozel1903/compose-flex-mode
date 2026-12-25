package io.github.halilozel1903.flexmode

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import androidx.annotation.FloatRange
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import androidx.compose.ui.platform.LocalContext

/**
 * The angle between the two halves in degrees, from 0 (closed) to 180 (flat), or `null` on a device without a
 * hinge sensor and before its first reading.
 *
 * Use it for effects that follow the hand of the user. For layout, use [FlexScaffold] or [rememberFlexPosture]:
 * they say where the fold is, and the system decides there when "half open" starts.
 *
 * The sensor needs Android 11 and runs only while the composable is in the composition.
 */
@Composable
public fun rememberHingeAngle(): State<Float?> {
    val context = LocalContext.current
    return produceState<Float?>(null, context) {
        val manager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val sensor = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            manager?.getDefaultSensor(Sensor.TYPE_HINGE_ANGLE)
        } else {
            null
        }
        if (manager == null || sensor == null) return@produceState

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                value = event.values[0].coerceIn(0f, 180f)
            }

            override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) = Unit
        }
        manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
        awaitDispose { manager.unregisterListener(listener) }
    }
}

/**
 * Maps a hinge [angle] to a progress from 0 at [from] degrees to 1 at [to] degrees, clamped on both ends.
 * [from] may be larger than [to], for an effect that grows while the device closes.
 */
@FloatRange(from = 0.0, to = 1.0)
public fun hingeProgress(angle: Float, from: Float = 90f, to: Float = 180f): Float {
    require(from != to) { "from and to must differ" }
    return ((angle - from) / (to - from)).coerceIn(0f, 1f)
}
