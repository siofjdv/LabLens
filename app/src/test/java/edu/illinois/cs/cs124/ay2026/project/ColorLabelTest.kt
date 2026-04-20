package edu.illinois.cs.cs124.ay2026.project

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ColorLabelTest {

    // ---- NONE has no color ----

    @Test
    fun noneReturnsNull() {
        assertNull(colorLabelArgb(ColorLabel.NONE))
    }

    // ---- every named label has a color ----

    @Test
    fun redReturnsNonNull() {
        assertNotNull(colorLabelArgb(ColorLabel.RED))
    }

    @Test
    fun yellowReturnsNonNull() {
        assertNotNull(colorLabelArgb(ColorLabel.YELLOW))
    }

    @Test
    fun greenReturnsNonNull() {
        assertNotNull(colorLabelArgb(ColorLabel.GREEN))
    }

    @Test
    fun blueReturnsNonNull() {
        assertNotNull(colorLabelArgb(ColorLabel.BLUE))
    }

    // ---- all named labels produce distinct colors ----

    @Test
    fun namedLabelsHaveDistinctColors() {
        val named = ColorLabel.entries.filter { it != ColorLabel.NONE }
        val colors = named.map { colorLabelArgb(it) }
        assertEquals("Each label must map to a unique color", colors.size, colors.toSet().size)
    }

    // ---- colors are opaque (full alpha) ----

    @Test
    fun allColorsAreOpaque() {
        for (label in ColorLabel.entries.filter { it != ColorLabel.NONE }) {
            val argb = colorLabelArgb(label)!!
            val alpha = (argb ushr 24) and 0xFF
            assertEquals("$label must be fully opaque", 0xFF, alpha)
        }
    }

    // ---- round-trip: name stored in SavedItem parses back correctly ----

    @Test
    fun colorLabelFromNameRoundTrips() {
        for (label in ColorLabel.entries) {
            assertEquals(label, ColorLabel.fromName(label.name))
        }
    }

    @Test
    fun colorLabelFromEmptyNameReturnsNone() {
        assertEquals(ColorLabel.NONE, ColorLabel.fromName(""))
    }

    @Test
    fun colorLabelFromUnknownNameReturnsNone() {
        assertEquals(ColorLabel.NONE, ColorLabel.fromName("PURPLE"))
    }

    // ---- red hue check: red channel dominates ----

    @Test
    fun redLabelHasHighRedChannel() {
        val argb = colorLabelArgb(ColorLabel.RED)!!
        val r = (argb ushr 16) and 0xFF
        val g = (argb ushr 8)  and 0xFF
        val b =  argb           and 0xFF
        assertTrue("Red label should have red channel > green and blue", r > g && r > b)
    }

    // ---- green hue check: green channel dominates ----

    @Test
    fun greenLabelHasHighGreenChannel() {
        val argb = colorLabelArgb(ColorLabel.GREEN)!!
        val r = (argb ushr 16) and 0xFF
        val g = (argb ushr 8)  and 0xFF
        val b =  argb           and 0xFF
        assertTrue("Green label should have green channel > red and blue", g > r && g > b)
    }

    // ---- blue hue check: blue channel dominates ----

    @Test
    fun blueLabelHasHighBlueChannel() {
        val argb = colorLabelArgb(ColorLabel.BLUE)!!
        val r = (argb ushr 16) and 0xFF
        val g = (argb ushr 8)  and 0xFF
        val b =  argb           and 0xFF
        assertTrue("Blue label should have blue channel > red", b > r)
    }
}
