package io.github.halilozel1903.flexmode.sample

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.halilozel1903.flexmode.FlatArrangement
import io.github.halilozel1903.flexmode.FlexScaffold
import kotlin.math.PI
import kotlin.math.sin

private const val DURATION_SECONDS = 180f

@Composable
fun PlayerScreen() {
    var playing by rememberSaveable { mutableStateOf(false) }
    var seconds by rememberSaveable { mutableFloatStateOf(108f) }
    LaunchedEffect(playing) {
        if (!playing) return@LaunchedEffect
        var last = withFrameMillis { it }
        while (true) {
            withFrameMillis { now ->
                seconds = (seconds + (now - last) / 1000f) % DURATION_SECONDS
                last = now
            }
        }
    }
    FlexScaffold(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        flat = FlatArrangement.Stacked(0.45f),
        stage = { DemoFilm(progress = seconds / DURATION_SECONDS, seconds = seconds) },
        controls = {
            Column(
                Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
                    .padding(horizontal = 28.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceEvenly,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "Dawn to Dusk",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        if (isFlexed) "Hands free on the table" else "Fold halfway for flex mode",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Column(Modifier.widthIn(max = 640.dp)) {
                    Slider(value = seconds, onValueChange = { seconds = it }, valueRange = 0f..DURATION_SECONDS)
                    Row(Modifier.fillMaxWidth()) {
                        Text(timestamp(seconds), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.weight(1f))
                        Text(timestamp(DURATION_SECONDS), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(24.dp), verticalAlignment = Alignment.CenterVertically) {
                    FilledTonalIconButton(
                        onClick = { seconds = (seconds - 10f).coerceAtLeast(0f) },
                        modifier = Modifier.size(64.dp),
                    ) { Icon(Icons.Back10, "Back 10 seconds", Modifier.size(28.dp)) }
                    FilledIconButton(
                        onClick = { playing = !playing },
                        modifier = Modifier.size(88.dp),
                        shape = CircleShape,
                    ) {
                        Icon(
                            if (playing) Icons.Pause else Icons.Play,
                            if (playing) "Pause" else "Play",
                            Modifier.size(40.dp),
                        )
                    }
                    FilledTonalIconButton(
                        onClick = { seconds = (seconds + 10f).coerceAtMost(DURATION_SECONDS) },
                        modifier = Modifier.size(64.dp),
                    ) { Icon(Icons.Forward10, "Forward 10 seconds", Modifier.size(28.dp)) }
                }
            }
        },
    )
}

private fun timestamp(seconds: Float): String = "%d:%02d".format(seconds.toInt() / 60, seconds.toInt() % 60)

/** A landscape drawn by the sample in place of a video: the sun crosses the sky as the film plays. */
@Composable
private fun DemoFilm(progress: Float, seconds: Float) {
    Box(Modifier.fillMaxSize()) {
        Canvas(Modifier.fillMaxSize()) {
            val height = sin(progress * PI).toFloat()
            val top = lerp(Color(0xFF1B1440), Color(0xFF3E8ED0), height)
            val horizon = lerp(Color(0xFFFF7A59), Color(0xFFFFE3B0), height)
            drawRect(Brush.verticalGradient(listOf(top, horizon), endY = size.height * 0.8f))
            val sun = Offset(size.width * (0.1f + 0.8f * progress), size.height * (0.72f - 0.45f * height))
            val radius = size.minDimension * 0.09f
            drawCircle(
                Brush.radialGradient(listOf(Color(0x99FFF3D6), Color.Transparent), sun, radius * 4),
                radius * 4,
                sun,
            )
            drawCircle(Color(0xFFFFF3D6), radius, sun)
            repeat(4) { layer ->
                val depth = layer / 3f
                val base = size.height * (0.58f + 0.11f * layer)
                val ridge = Path().apply {
                    moveTo(0f, size.height)
                    for (step in 0..60) {
                        val x = step / 60f
                        val wave = sin(x * (5 + 2 * layer) + layer * 1.7f + seconds * 0.02f * (layer + 1)) * 0.05f +
                            sin(x * (13 + 5 * layer) + layer) * 0.018f
                        lineTo(x * size.width, base - wave * size.height)
                    }
                    lineTo(size.width, size.height)
                    close()
                }
                drawPath(ridge, lerp(lerp(horizon, top, 0.55f), Color(0xFF17122B), 0.25f + 0.7f * depth))
            }
        }
    }
}
