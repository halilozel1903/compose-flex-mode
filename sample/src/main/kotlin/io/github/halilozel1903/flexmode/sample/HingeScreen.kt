package io.github.halilozel1903.flexmode.sample

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import io.github.halilozel1903.flexmode.FlatArrangement
import io.github.halilozel1903.flexmode.FlexScaffold
import io.github.halilozel1903.flexmode.hingeProgress
import io.github.halilozel1903.flexmode.rememberHingeAngle
import kotlin.math.roundToInt

@Composable
fun HingeScreen() {
    val sensor by rememberHingeAngle()
    var manual by rememberSaveable { mutableFloatStateOf(120f) }
    val angle = sensor ?: manual
    val light = hingeProgress(angle, from = 30f, to = 180f)

    FlexScaffold(
        modifier = Modifier.fillMaxSize().background(lerp(Color(0xFF0E0C0B), Color(0xFF5C3A1E), light)),
        flat = FlatArrangement.Stacked(0.5f),
        stage = {
            Canvas(Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2, size.height * 0.55f)
                val glow = size.minDimension * (0.25f + 0.2f * light)
                drawCircle(
                    Brush.radialGradient(listOf(Color(0xFFFFD9A0).copy(alpha = light), Color.Transparent), center, glow),
                    glow,
                    center,
                )
                // The device from the side: one half lies on the table, the other opens with the hinge.
                val half = size.minDimension * 0.3f
                val thickness = 14.dp.toPx()
                val bar = Size(half, thickness)
                val corner = CornerRadius(thickness / 2)
                val origin = Offset(center.x, center.y - thickness / 2)
                drawRoundRect(Color(0xFFF1E6DF), origin, bar, corner)
                rotate(-angle, center) { drawRoundRect(Color(0xFFFFB787), origin, bar, corner) }
            }
        },
        controls = {
            Column(
                Modifier.fillMaxSize().navigationBarsPadding().padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    "${angle.roundToInt()}\u00B0",
                    style = MaterialTheme.typography.displayLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    if (sensor != null) "From the hinge sensor" else "No hinge sensor: drag the slider",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (sensor == null) {
                    Box(Modifier.widthIn(max = 480.dp).padding(top = 16.dp)) {
                        Slider(value = manual, onValueChange = { manual = it }, valueRange = 0f..180f)
                    }
                }
            }
        },
    )
}
