package io.github.halilozel1903.flexmode

import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class FlexBoundsTest {
    private val phone = IntSize(1080, 2640)
    private val seamless = FlexPosture.Tabletop(IntRect(0, 1320, 1080, 1320))

    @Test
    fun `tabletop puts the stage above and the controls below the fold`() {
        val bounds = flexBounds(phone, seamless)
        assertEquals(IntRect(0, 0, 1080, 1320), bounds.stage)
        assertEquals(IntRect(0, 1320, 1080, 2640), bounds.controls)
    }

    @Test
    fun `nothing is placed on a hinge with a height`() {
        val bounds = flexBounds(phone, FlexPosture.Tabletop(IntRect(0, 1300, 1080, 1340)))
        assertEquals(1300, bounds.stage.bottom)
        assertEquals(1340, bounds.controls.top)
    }

    @Test
    fun `the fold is moved into the coordinates of the container`() {
        val bounds = flexBounds(IntSize(1080, 2440), seamless, positionInWindow = IntOffset(0, 200))
        assertEquals(1120, bounds.stage.bottom)
        assertEquals(IntRect(0, 1120, 1080, 2440), bounds.controls)
    }

    @Test
    fun `a container that the fold does not cross stays flat`() {
        val upperHalf = IntSize(1080, 1000)
        val bounds = flexBounds(upperHalf, seamless, FlatArrangement.Stacked(0.6f))
        assertEquals(600, bounds.stage.bottom)
        assertEquals(IntRect(0, 600, 1080, 1000), bounds.controls)
    }

    @Test
    fun `book posture puts the areas side by side and mirrors them in rtl`() {
        val book = FlexPosture.Book(IntRect(1000, 0, 1020, 1800))
        val size = IntSize(2020, 1800)
        val ltr = flexBounds(size, book)
        assertEquals(IntRect(0, 0, 1000, 1800), ltr.stage)
        assertEquals(IntRect(1020, 0, 2020, 1800), ltr.controls)
        val rtl = flexBounds(size, book, isRtl = true)
        assertEquals(ltr.controls, rtl.stage)
        assertEquals(ltr.stage, rtl.controls)
    }

    @Test
    fun `overlay gives both areas the whole container while flat`() {
        val bounds = flexBounds(phone, FlexPosture.Flat, FlatArrangement.Overlay)
        assertEquals(IntRect(0, 0, 1080, 2640), bounds.stage)
        assertEquals(bounds.stage, bounds.controls)
    }

    @Test
    fun `stage fraction is validated`() {
        assertFailsWith<IllegalArgumentException> { FlatArrangement.Stacked(1.2f) }
    }

    @Test
    fun `hinge progress is clamped and can run backwards`() {
        assertEquals(0f, hingeProgress(60f))
        assertEquals(0.5f, hingeProgress(135f))
        assertEquals(1f, hingeProgress(180f))
        assertEquals(0.75f, hingeProgress(90f, from = 180f, to = 60f))
    }
}
