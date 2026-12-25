package io.github.halilozel1903.flexmode

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.AnimationVector4D
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.TwoWayConverter
import androidx.compose.animation.core.animateValueAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.round
import kotlin.math.roundToInt

/** What the content of a [FlexScaffold] can know about the scaffold. */
@Immutable
public class FlexScope internal constructor(
    /** The posture the scaffold is laid out for. */
    public val posture: FlexPosture,
) {
    /** `true` while the stage and the controls are on different sides of the fold. */
    public val isFlexed: Boolean get() = posture.isFlexed
}

/**
 * Two areas that move to the two halves of a half-open foldable.
 *
 * In tabletop posture the [stage] fills the half that stands up and the [controls] fill the half that lies on
 * the table. In book posture they sit side by side. While the device is flat they follow [flat]. The areas slide
 * to their new places when the posture changes, and both keep their state because they never leave the
 * composition.
 *
 * The scaffold fills the space it gets, so it needs a bounded width and height.
 * Nothing is placed on the fold itself. Give each area its own background, or put one behind the scaffold.
 *
 * @param stage The part people look at: a video, a camera preview, a call.
 * @param controls The part people touch.
 * @param flat Where the areas go while the device is flat.
 * @param animationSpec How the areas move when the posture changes.
 */
@Composable
public fun FlexScaffold(
    stage: @Composable FlexScope.() -> Unit,
    controls: @Composable FlexScope.() -> Unit,
    modifier: Modifier = Modifier,
    flat: FlatArrangement = FlatArrangement.Stacked(),
    animationSpec: AnimationSpec<IntRect> = FlexScaffoldDefaults.AnimationSpec,
) {
    val posture by rememberFlexPosture()
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val scope = remember(posture) { FlexScope(posture) }
    var position by remember { mutableStateOf<IntOffset?>(null) }
    // The position in the window is known after the first placement. Jump there instead of sliding.
    var animate by remember { mutableStateOf(false) }
    LaunchedEffect(position != null) {
        if (position != null) {
            withFrameNanos { }
            animate = true
        }
    }

    BoxWithConstraints(modifier.onGloballyPositioned { position = it.positionInWindow().round() }) {
        val size = IntSize(constraints.maxWidth, constraints.maxHeight)
        val target = flexBounds(size, posture, flat, position ?: IntOffset.Zero, isRtl)
        val spec = if (animate) animationSpec else snap()
        val stageBounds by animateValueAsState(target.stage, IntRectConverter, spec, label = "stage")
        val controlsBounds by animateValueAsState(target.controls, IntRectConverter, spec, label = "controls")
        Layout(
            content = {
                Box(Modifier.clipToBounds(), propagateMinConstraints = true) { scope.stage() }
                Box(Modifier.clipToBounds(), propagateMinConstraints = true) { scope.controls() }
            },
        ) { measurables, _ ->
            val bounds = listOf(stageBounds, controlsBounds)
            val placeables = measurables.mapIndexed { index, measurable ->
                // A bouncy spec can overshoot into a negative size.
                val width = bounds[index].width.coerceAtLeast(0)
                val height = bounds[index].height.coerceAtLeast(0)
                measurable.measure(Constraints.fixed(width, height))
            }
            layout(size.width, size.height) {
                placeables.forEachIndexed { index, placeable -> placeable.place(bounds[index].topLeft) }
            }
        }
    }
}

private val IntRectConverter = TwoWayConverter<IntRect, AnimationVector4D>(
    convertToVector = {
        AnimationVector4D(it.left.toFloat(), it.top.toFloat(), it.right.toFloat(), it.bottom.toFloat())
    },
    convertFromVector = { IntRect(it.v1.roundToInt(), it.v2.roundToInt(), it.v3.roundToInt(), it.v4.roundToInt()) },
)

/** Defaults for [FlexScaffold]. */
public object FlexScaffoldDefaults {
    /** A spring without bounce. */
    public val AnimationSpec: AnimationSpec<IntRect> = spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMediumLow,
        visibilityThreshold = IntRect(1, 1, 1, 1),
    )
}
