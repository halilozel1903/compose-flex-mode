package io.github.halilozel1903.flexmode

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize

/** The cursor that a [FlexTouchpad] moves and [flexCursor] draws. */
@Stable
public class FlexCursorState internal constructor() {
    /** The size of the area with the cursor, in pixels. */
    public var areaSize: Size by mutableStateOf(Size.Zero)
        private set

    private var moved: Offset? by mutableStateOf(null)

    /** The tip of the cursor, in pixels from the top left of the area. It starts in the middle. */
    public val position: Offset
        get() = (moved ?: Offset(areaSize.width / 2, areaSize.height / 2)).coerceInto(areaSize)

    /** Moves the cursor by [delta] pixels and keeps it inside the area. */
    public fun moveBy(delta: Offset) {
        moveTo(position + delta)
    }

    /** Moves the cursor to [target], or to the nearest point inside the area. */
    public fun moveTo(target: Offset) {
        moved = target.coerceInto(areaSize)
    }

    internal fun onAreaSize(size: Size) {
        val old = areaSize
        val current = moved
        // Keep the cursor over the same content when the stage grows or shrinks.
        if (current != null && old.width > 0 && old.height > 0) {
            moved = Offset(current.x / old.width * size.width, current.y / old.height * size.height)
        }
        areaSize = size
    }
}

private fun Offset.coerceInto(size: Size) = Offset(x.coerceIn(0f, size.width), y.coerceIn(0f, size.height))

/** Creates and remembers a [FlexCursorState]. */
@Composable
public fun rememberFlexCursorState(): FlexCursorState = remember { FlexCursorState() }

/**
 * A touchpad for the half that lies on the table, so the user doesn't have to reach up and tip the device over.
 *
 * One finger moves the cursor, a tap calls [onClick] with the position of the cursor, and two fingers call
 * [onScroll]. Draw the cursor on the stage with [flexCursor].
 *
 * @param state The cursor to move.
 * @param sensitivity How far the cursor moves for each pixel of the finger.
 * @param content Drawn inside the touchpad, for example a hint.
 */
@Composable
public fun FlexTouchpad(
    state: FlexCursorState,
    modifier: Modifier = Modifier,
    onClick: (position: Offset) -> Unit = {},
    onScroll: (delta: Offset) -> Unit = {},
    sensitivity: Float = 1.6f,
    content: @Composable BoxScope.() -> Unit = {},
) {
    val currentOnClick by rememberUpdatedState(onClick)
    val currentOnScroll by rememberUpdatedState(onScroll)
    val currentSensitivity by rememberUpdatedState(sensitivity)
    Box(
        modifier.pointerInput(state) {
            awaitEachGesture {
                val down = awaitFirstDown()
                down.consume()
                var travelled = Offset.Zero
                var isTap = true
                do {
                    val event = awaitPointerEvent()
                    val pressed = event.changes.filter { it.pressed }
                    if (pressed.isNotEmpty()) {
                        val delta = pressed.fold(Offset.Zero) { sum, it -> sum + it.positionChange() } /
                            pressed.size.toFloat()
                        travelled += delta
                        if (travelled.getDistance() > viewConfiguration.touchSlop) isTap = false
                        if (pressed.size > 1) {
                            isTap = false
                            currentOnScroll(delta)
                        } else if (!isTap) {
                            state.moveBy(delta * currentSensitivity)
                        }
                    }
                    val up = event.changes.last()
                    if (up.uptimeMillis - down.uptimeMillis > viewConfiguration.longPressTimeoutMillis) isTap = false
                    event.changes.forEach { it.consume() }
                } while (pressed.isNotEmpty())
                if (isTap) currentOnClick(state.position)
            }
        },
        content = content,
    )
}

/** Draws the cursor of [state] over the content and keeps it inside its bounds. */
public fun Modifier.flexCursor(
    state: FlexCursorState,
    visible: Boolean = true,
    color: Color = Color.White,
    outline: Color = Color.Black,
    size: Dp = 24.dp,
): Modifier = this
    .onSizeChanged { state.onAreaSize(it.toSize()) }
    .drawWithContent {
        drawContent()
        if (visible) {
            translate(state.position.x, state.position.y) {
                scale(size.toPx() / CURSOR_HEIGHT, pivot = Offset.Zero) {
                    drawPath(cursorPath, outline, style = Stroke(width = 3f))
                    drawPath(cursorPath, color)
                }
            }
        }
    }

private const val CURSOR_HEIGHT = 20f

/** An arrow with its tip at the origin, [CURSOR_HEIGHT] units high. */
private val cursorPath = Path().apply {
    moveTo(0f, 0f)
    lineTo(0f, 17f)
    lineTo(4.2f, 13.2f)
    lineTo(7f, 19.6f)
    lineTo(9.8f, 18.4f)
    lineTo(7f, 12.2f)
    lineTo(12.4f, 12.2f)
    close()
}
