package io.github.halilozel1903.flexmode.sample

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.halilozel1903.flexmode.FlatArrangement
import io.github.halilozel1903.flexmode.FlexScaffold
import io.github.halilozel1903.flexmode.FlexTouchpad
import io.github.halilozel1903.flexmode.flexCursor
import io.github.halilozel1903.flexmode.rememberFlexCursorState

private val swatches = listOf(
    "Ember" to Color(0xFFE4572E),
    "Honey" to Color(0xFFF3A712),
    "Moss" to Color(0xFF6A994E),
    "Lagoon" to Color(0xFF2A9D8F),
    "Dusk" to Color(0xFF577590),
    "Plum" to Color(0xFF7B4B94),
)

@Composable
fun TouchpadScreen() {
    val cursor = rememberFlexCursorState()
    var selected by rememberSaveable { mutableIntStateOf(1) }
    val bounds = remember { mutableStateMapOf<Int, Rect>() }
    var stage by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val hovered = bounds.entries.firstOrNull { cursor.position in it.value }?.key

    FlexScaffold(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        flat = FlatArrangement.Stacked(0.55f),
        stage = {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(swatches[selected].second.copy(alpha = 0.22f))
                    .onGloballyPositioned { stage = it }
                    .flexCursor(cursor),
            ) {
                Box(Modifier.fillMaxSize().statusBarsPadding().padding(16.dp)) {
                    Swatches(
                        selected = selected,
                        hovered = hovered,
                        onPositioned = { index, tile ->
                            stage?.let { bounds[index] = it.localBoundingBoxOf(tile) }
                        },
                    )
                }
            }
        },
        controls = {
            Column(
                Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.navigationBars).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(
                    "Picked: ${swatches[selected].first}",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                FlexTouchpad(
                    state = cursor,
                    onClick = { position ->
                        bounds.entries.firstOrNull { position in it.value }?.let { selected = it.key }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest, RoundedCornerShape(32.dp)),
                ) {
                    Text(
                        "Drag to move, tap to pick",
                        Modifier.align(Alignment.Center),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        },
    )
}

@Composable
private fun Swatches(
    selected: Int,
    hovered: Int?,
    onPositioned: (index: Int, tile: LayoutCoordinates) -> Unit,
) {
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        swatches.indices.chunked(3).forEach { row ->
            Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { index ->
                    val shape = RoundedCornerShape(if (index == selected) 40.dp else 24.dp)
                    Box(
                        Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .onGloballyPositioned { onPositioned(index, it) }
                            .background(swatches[index].second, shape)
                            .border(4.dp, if (index == hovered) Color.White else Color.Transparent, shape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(swatches[index].first, color = Color.White, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}
