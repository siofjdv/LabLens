package edu.illinois.cs.cs124.ay2026.project

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HapticFeedbackTest {

    // ---- disabled: always returns null ----

    @Test
    fun saveReturnsNullWhenDisabled() {
        assertNull(hapticConstant(HapticEvent.SAVE, enabled = false))
    }

    @Test
    fun copyReturnsNullWhenDisabled() {
        assertNull(hapticConstant(HapticEvent.COPY_CITATION, enabled = false))
    }

    @Test
    fun allEventsReturnNullWhenDisabled() {
        for (event in HapticEvent.entries) {
            assertNull(hapticConstant(event, enabled = false))
        }
    }

    // ---- enabled: returns a non-null, non-negative int ----

    @Test
    fun saveReturnsNonNullWhenEnabled() {
        assertNotNull(hapticConstant(HapticEvent.SAVE, enabled = true))
    }

    @Test
    fun copyReturnsNonNullWhenEnabled() {
        assertNotNull(hapticConstant(HapticEvent.COPY_CITATION, enabled = true))
    }

    @Test
    fun allConstantsAreNonNegativeWhenEnabled() {
        for (event in HapticEvent.entries) {
            val constant = hapticConstant(event, enabled = true)
            assertNotNull(constant)
            assertTrue(constant!! >= 0)
        }
    }

    // ---- save and copy-citation use distinct constants ----

    @Test
    fun saveAndCopyHaveDifferentConstants() {
        val saveConst = hapticConstant(HapticEvent.SAVE, enabled = true)
        val copyConst = hapticConstant(HapticEvent.COPY_CITATION, enabled = true)
        assertNotEquals(saveConst, copyConst)
    }

    // ---- exact values match known Android HapticFeedbackConstants ----

    @Test
    fun saveUsesVirtualKeyConstant() {
        // HapticFeedbackConstants.VIRTUAL_KEY == 1 (API 1+)
        assertEquals(1, hapticConstant(HapticEvent.SAVE, enabled = true))
    }

    @Test
    fun copyUsesClockTickConstant() {
        // HapticFeedbackConstants.CLOCK_TICK == 4 (API 21+)
        assertEquals(4, hapticConstant(HapticEvent.COPY_CITATION, enabled = true))
    }
}
