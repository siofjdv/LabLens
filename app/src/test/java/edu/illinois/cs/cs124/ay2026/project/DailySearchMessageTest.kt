package edu.illinois.cs.cs124.ay2026.project

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DailySearchMessageTest {

    // ---- zero searches ----

    @Test
    fun zeroSearchesShowsStartPrompt() {
        val msg = dailySearchMessage(0)
        assertEquals("No searches yet today — start exploring!", msg)
    }

    // ---- singular vs. plural ----

    @Test
    fun oneSearchUsesSingularTime() {
        val msg = dailySearchMessage(1)
        assertTrue("Expected 'time' (singular), got: $msg", msg.contains("1 time today"))
    }

    @Test
    fun twoSearchesUsePluralTimes() {
        val msg = dailySearchMessage(2)
        assertTrue("Expected 'times' (plural), got: $msg", msg.contains("2 times today"))
    }

    // ---- count is embedded in the message ----

    @Test
    fun countFiveEmbeddedInMessage() {
        val msg = dailySearchMessage(5)
        assertTrue("Expected '5' in message, got: $msg", msg.contains("5"))
    }

    @Test
    fun countTenEmbeddedInMessage() {
        val msg = dailySearchMessage(10)
        assertTrue("Expected '10' in message, got: $msg", msg.contains("10"))
    }

    // ---- motivational suffix changes by tier ----

    @Test
    fun lowCountUsesKeepExploring() {
        // 1–4 searches: encouraging start
        val msg = dailySearchMessage(3)
        assertTrue("Expected 'keep exploring' in message, got: $msg",
            msg.contains("keep exploring", ignoreCase = true))
    }

    @Test
    fun midCountUsesKeepExploring() {
        // 5–9 searches: active user
        val msg = dailySearchMessage(7)
        assertTrue("Expected 'keep exploring' in message, got: $msg",
            msg.contains("keep exploring", ignoreCase = true))
    }

    @Test
    fun highCountUsesGreatWork() {
        // 10+ searches: power user
        val msg = dailySearchMessage(10)
        assertTrue("Expected 'great work' in message, got: $msg",
            msg.contains("great work", ignoreCase = true))
    }

    @Test
    fun veryHighCountStillWorks() {
        val msg = dailySearchMessage(99)
        assertTrue("Expected '99' in message, got: $msg", msg.contains("99"))
    }
}
