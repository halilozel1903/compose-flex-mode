package io.github.halilozel1903.flexmode

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntRect
import androidx.window.layout.FoldingFeature
import androidx.window.layout.WindowInfoTracker

/** How the device is folded right now, as far as the current window is concerned. */
@Immutable
public sealed interface FlexPosture {

    /** Fully open, closed, or a device without a fold. */
    public data object Flat : FlexPosture

    /**
     * Half open with a horizontal fold: a flip phone standing on a table, or a book-style foldable
     * turned sideways like a small laptop.
     *
     * @property fold The fold in window coordinates, in pixels. Its height is 0 on a seamless display.
     */
    public data class Tabletop(val fold: IntRect) : FlexPosture

    /**
     * Half open with a vertical fold: held like a book.
     *
     * @property fold The fold in window coordinates, in pixels. Its width is 0 on a seamless display.
     */
    public data class Book(val fold: IntRect) : FlexPosture
}

/** `true` while the device is half open, in either direction. */
public val FlexPosture.isFlexed: Boolean
    get() = this !is FlexPosture.Flat

internal val LocalFlexPostureOverride = staticCompositionLocalOf<FlexPosture?> { null }

/**
 * Makes everything in [content] behave as if the device were in [posture].
 * Use it for previews and screenshot tests, where there is no hinge.
 */
@Composable
public fun FlexPostureOverride(posture: FlexPosture, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalFlexPostureOverride provides posture, content = content)
}

/** The current [FlexPosture], updated while the user folds and unfolds the device. */
@Composable
public fun rememberFlexPosture(): State<FlexPosture> {
    val override = LocalFlexPostureOverride.current
    if (override != null) return rememberUpdatedState(override)

    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    return produceState<FlexPosture>(FlexPosture.Flat, activity) {
        if (activity == null) return@produceState
        WindowInfoTracker.getOrCreate(activity).windowLayoutInfo(activity).collect { info ->
            value = info.displayFeatures.filterIsInstance<FoldingFeature>().firstOrNull().toPosture()
        }
    }
}

internal fun FoldingFeature?.toPosture(): FlexPosture {
    if (this == null || state != FoldingFeature.State.HALF_OPENED) return FlexPosture.Flat
    val fold = IntRect(bounds.left, bounds.top, bounds.right, bounds.bottom)
    return when (orientation) {
        FoldingFeature.Orientation.HORIZONTAL -> FlexPosture.Tabletop(fold)
        else -> FlexPosture.Book(fold)
    }
}

internal tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
