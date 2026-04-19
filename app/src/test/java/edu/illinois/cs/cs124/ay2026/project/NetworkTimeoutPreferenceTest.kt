package edu.illinois.cs.cs124.ay2026.project

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NetworkTimeoutPreferenceTest {

    // ---- exact second values ----

    @Test
    fun fiveSecondTimeoutIsCorrect() {
        assertEquals(5L, timeoutSeconds(NetworkTimeoutPreference.FIVE))
    }

    @Test
    fun tenSecondTimeoutIsCorrect() {
        assertEquals(10L, timeoutSeconds(NetworkTimeoutPreference.TEN))
    }

    @Test
    fun thirtySecondTimeoutIsCorrect() {
        assertEquals(30L, timeoutSeconds(NetworkTimeoutPreference.THIRTY))
    }

    // ---- ordering: shorter options are actually shorter ----

    @Test
    fun timeoutsAreOrdered() {
        assertTrue(timeoutSeconds(NetworkTimeoutPreference.FIVE)
                < timeoutSeconds(NetworkTimeoutPreference.TEN))
        assertTrue(timeoutSeconds(NetworkTimeoutPreference.TEN)
                < timeoutSeconds(NetworkTimeoutPreference.THIRTY))
    }

    // ---- all values are positive ----

    @Test
    fun allTimeoutsArePositive() {
        for (pref in NetworkTimeoutPreference.entries) {
            assertTrue(timeoutSeconds(pref) > 0L)
        }
    }

    // ---- label for display in settings ----

    @Test
    fun fiveLabelContainsNumber() {
        assertTrue(timeoutLabel(NetworkTimeoutPreference.FIVE).contains("5"))
    }

    @Test
    fun tenLabelContainsNumber() {
        assertTrue(timeoutLabel(NetworkTimeoutPreference.TEN).contains("10"))
    }

    @Test
    fun thirtyLabelContainsNumber() {
        assertTrue(timeoutLabel(NetworkTimeoutPreference.THIRTY).contains("30"))
    }

    @Test
    fun allLabelsContainSecondUnit() {
        for (pref in NetworkTimeoutPreference.entries) {
            assertTrue(
                "Expected 's' unit in label for $pref",
                timeoutLabel(pref).contains("s", ignoreCase = true)
            )
        }
    }
}
