package io.github.halilozel1903.flexmode.sample

import android.graphics.Color
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import io.github.halilozel1903.flexmode.isFlexed
import io.github.halilozel1903.flexmode.rememberFlexPosture
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Every screen is dark, so the status bar icons are light.
        val bars = SystemBarStyle.dark(Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
        // scripts/screenshots.sh opens a screen directly and waits for its log line.
        val scene = intent.getStringExtra("scene")
        setContent {
            SampleTheme {
                SampleApp(startScreen = Screen.entries.firstOrNull { it.name.equals(scene, ignoreCase = true) })
            }
            if (scene != null) {
                val posture by rememberFlexPosture()
                LaunchedEffect(posture) {
                    delay(1_500) // the areas slide for less than a second
                    Log.i("SampleScene", "SCENE_READY $scene-${if (posture.isFlexed) "flex" else "flat"}")
                }
            }
        }
    }
}
