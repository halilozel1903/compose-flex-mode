package io.github.halilozel1903.flexmode

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import kotlin.math.roundToInt

/** Where the two areas go while the device is flat. */
@Immutable
public sealed interface FlatArrangement {

    /**
     * The stage on top and the controls under it.
     *
     * @property stageFraction The share of the height that the stage gets, from 0 to 1.
     */
    public data class Stacked(val stageFraction: Float = 0.5f) : FlatArrangement {
        init {
            require(stageFraction in 0f..1f) { "stageFraction must be between 0 and 1, was $stageFraction" }
        }
    }

    /** Both areas fill the whole space, with the controls drawn over the stage, like a full screen player. */
    public data object Overlay : FlatArrangement
}

/** The two areas of a [FlexScaffold], in its own coordinates. */
@Immutable
public data class FlexBounds(val stage: IntRect, val controls: IntRect)

/**
 * Splits a container of [size] into a stage and a controls area for [posture].
 *
 * The fold is given in window coordinates, so [positionInWindow] says where the container starts. A fold that
 * doesn't cross the container leaves it in its [flat] arrangement, for example when the scaffold is only in
 * the upper half of the window.
 */
public fun flexBounds(
    size: IntSize,
    posture: FlexPosture,
    flat: FlatArrangement = FlatArrangement.Stacked(),
    positionInWindow: IntOffset = IntOffset.Zero,
    isRtl: Boolean = false,
): FlexBounds {
    val whole = IntRect(IntOffset.Zero, size)
    when (posture) {
        is FlexPosture.Tabletop -> {
            val top = posture.fold.top - positionInWindow.y
            val bottom = posture.fold.bottom - positionInWindow.y
            if (top > 0 && bottom < size.height) {
                return FlexBounds(
                    stage = IntRect(0, 0, size.width, top),
                    controls = IntRect(0, bottom, size.width, size.height),
                )
            }
        }
        is FlexPosture.Book -> {
            val left = posture.fold.left - positionInWindow.x
            val right = posture.fold.right - positionInWindow.x
            if (left > 0 && right < size.width) {
                val leftSide = IntRect(0, 0, left, size.height)
                val rightSide = IntRect(right, 0, size.width, size.height)
                return if (isRtl) FlexBounds(rightSide, leftSide) else FlexBounds(leftSide, rightSide)
            }
        }
        FlexPosture.Flat -> Unit
    }
    return when (flat) {
        is FlatArrangement.Stacked -> {
            val split = (size.height * flat.stageFraction).roundToInt()
            FlexBounds(IntRect(0, 0, size.width, split), IntRect(0, split, size.width, size.height))
        }
        FlatArrangement.Overlay -> FlexBounds(whole, whole)
    }
}
