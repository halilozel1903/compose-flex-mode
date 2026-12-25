package io.github.halilozel1903.flexmode.sample

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class Screen(val title: String, val summary: String) {
    Player("Player", "A video on the stage, its controls on the table"),
    Touchpad("Touchpad", "Move a cursor on the stage without reaching up"),
    Hinge("Hinge", "A lamp that follows the hinge angle"),
}

@Composable
fun SampleTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Color(0xFFFFB787),
            onPrimary = Color(0xFF4F2500),
            secondaryContainer = Color(0xFF4A3B30),
            onSecondaryContainer = Color(0xFFFFDCC4),
            background = Color(0xFF14110F),
            surface = Color(0xFF14110F),
            surfaceContainer = Color(0xFF231E1A),
            surfaceContainerHighest = Color(0xFF342D28),
            onSurface = Color(0xFFF1E6DF),
            onSurfaceVariant = Color(0xFFBFB1A7),
        ),
        content = content,
    )
}

@Composable
fun SampleApp(startScreen: Screen?) {
    var screen by rememberSaveable { mutableStateOf(startScreen) }
    BackHandler(enabled = screen != null) { screen = null }
    when (screen) {
        Screen.Player -> PlayerScreen()
        Screen.Touchpad -> TouchpadScreen()
        Screen.Hinge -> HingeScreen()
        null -> Menu(onOpen = { screen = it })
    }
}

@Composable
private fun Menu(onOpen: (Screen) -> Unit) {
    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).safeDrawingPadding().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Flex mode", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onSurface)
        Text(
            "Open a screen, then fold the device halfway and stand it on a table.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Screen.entries.forEach { screen ->
            Card(onClick = { onOpen(screen) }, shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp)) {
                    Text(screen.title, style = MaterialTheme.typography.titleLarge)
                    Text(screen.summary, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
