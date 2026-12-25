package io.github.halilozel1903.flexmode

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertTopPositionInRootIsEqualTo
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeRight
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import androidx.window.layout.FoldingFeature
import androidx.window.testing.layout.FoldingFeature
import androidx.window.testing.layout.TestWindowLayoutInfo
import androidx.window.testing.layout.WindowLayoutInfoPublisherRule
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w400dp-h960dp-mdpi")
class FlexScaffoldTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    @get:Rule val windowInfo = WindowLayoutInfoPublisherRule()

    private fun fold(state: FoldingFeature.State, orientation: FoldingFeature.Orientation) = TestWindowLayoutInfo(
        listOf(FoldingFeature(activity = compose.activity, state = state, orientation = orientation)),
    )

    @Test
    fun `follows the fold reported by WindowManager and keeps its state`() {
        var compositions by mutableIntStateOf(0)
        compose.setContent {
            FlexScaffold(
                flat = FlatArrangement.Stacked(0.25f),
                stage = {
                    rememberSaveable { compositions++ }
                    Box(Modifier.fillMaxSize().testTag("stage"))
                },
                controls = { Box(Modifier.fillMaxSize().testTag("controls")) },
            )
        }
        val whole = compose.onNodeWithTag("controls").getUnclippedBoundsInRoot().bottom
        compose.onNodeWithTag("stage").assertHeightIsEqualTo(whole * 0.25f)

        windowInfo.overrideWindowLayoutInfo(
            fold(FoldingFeature.State.HALF_OPENED, FoldingFeature.Orientation.HORIZONTAL),
        )
        compose.waitForIdle()
        val stage = compose.onNodeWithTag("stage").getUnclippedBoundsInRoot()
        val controls = compose.onNodeWithTag("controls").getUnclippedBoundsInRoot()
        assertTrue(stage.bottom <= controls.top)
        assertTrue(stage.bottom > whole * 0.4f, "the stage grew to the fold, was ${stage.bottom}")

        windowInfo.overrideWindowLayoutInfo(
            fold(FoldingFeature.State.FLAT, FoldingFeature.Orientation.HORIZONTAL),
        )
        compose.waitForIdle()
        compose.onNodeWithTag("stage").assertHeightIsEqualTo(whole * 0.25f)
        assertEquals(1, compositions)
    }

    @Test
    fun `posture can be overridden for previews`() {
        compose.setContent {
            FlexPostureOverride(FlexPosture.Tabletop(IntRect(0, 300, 400, 340))) {
                FlexScaffold(
                    stage = { Box(Modifier.testTag("stage")) },
                    controls = { Box(Modifier.testTag("controls")) },
                )
            }
        }
        val top = compose.onNodeWithTag("stage").getUnclippedBoundsInRoot().top
        assertEquals(0.dp, top)
        compose.onNodeWithTag("controls").assertTopPositionInRootIsEqualTo(
            compose.onNodeWithTag("stage").getUnclippedBoundsInRoot().bottom + 40.dp,
        )
    }

    @Test
    fun `touchpad moves the cursor and clicks where it points`() {
        val clicks = mutableListOf<Offset>()
        lateinit var cursor: FlexCursorState
        compose.setContent {
            cursor = rememberFlexCursorState()
            Box(Modifier.size(200.dp).flexCursor(cursor))
            FlexTouchpad(cursor, Modifier.size(200.dp).testTag("pad"), onClick = { clicks += it })
        }
        compose.waitForIdle()
        assertEquals(Offset(100f, 100f), cursor.position)

        compose.onNodeWithTag("pad").performTouchInput { swipeRight() }
        compose.waitForIdle()
        assertEquals(Offset(200f, 100f), cursor.position)
        assertTrue(clicks.isEmpty())

        compose.onNodeWithTag("pad").performTouchInput { click() }
        compose.waitForIdle()
        assertEquals(listOf(Offset(200f, 100f)), clicks)
    }
}
