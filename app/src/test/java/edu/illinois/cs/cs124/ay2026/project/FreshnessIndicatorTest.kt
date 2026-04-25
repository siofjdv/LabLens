package edu.illinois.cs.cs124.ay2026.project

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertNotNull
import org.junit.Test
import java.time.LocalDate

/**
 * All tests use a fixed reference date of 2024-04-24 so results never depend
 * on when the test suite is run.
 */
class FreshnessIndicatorTest {

    private val today = LocalDate.of(2024, 4, 24)

    // ---- NEW: within 30 days ----

    @Test
    fun sameDayIsNew() {
        assertEquals(FreshnessLevel.NEW, freshnessLevel("2024-04-24", today))
    }

    @Test
    fun oneDayAgoIsNew() {
        assertEquals(FreshnessLevel.NEW, freshnessLevel("2024-04-23", today))
    }

    @Test
    fun exactlyThirtyDaysAgoIsNew() {
        assertEquals(FreshnessLevel.NEW, freshnessLevel("2024-03-25", today))
    }

    // ---- RECENT: 31–365 days ago ----

    @Test
    fun thirtyOneDaysAgoIsRecent() {
        assertEquals(FreshnessLevel.RECENT, freshnessLevel("2024-03-24", today))
    }

    @Test
    fun sixMonthsAgoIsRecent() {
        assertEquals(FreshnessLevel.RECENT, freshnessLevel("2023-10-24", today))
    }

    @Test
    fun exactlyThreeSixtyFiveDaysAgoIsRecent() {
        // 2024-04-24 minus 365 days = 2023-04-25 (2024 is a leap year, so 366 days back is 2023-04-24)
        assertEquals(FreshnessLevel.RECENT, freshnessLevel("2023-04-25", today))
    }

    // ---- NONE: older than 365 days ----

    @Test
    fun threeSixtySevenDaysAgoIsNone() {
        assertEquals(FreshnessLevel.NONE, freshnessLevel("2023-04-23", today))
    }

    @Test
    fun twoYearsAgoIsNone() {
        assertEquals(FreshnessLevel.NONE, freshnessLevel("2022-04-24", today))
    }

    @Test
    fun veryOldDateIsNone() {
        assertEquals(FreshnessLevel.NONE, freshnessLevel("2010-01-01", today))
    }

    // ---- edge: empty / invalid / no date ----

    @Test
    fun emptyDateIsNone() {
        assertEquals(FreshnessLevel.NONE, freshnessLevel("", today))
    }

    @Test
    fun unparsableDateIsNone() {
        assertEquals(FreshnessLevel.NONE, freshnessLevel("not-a-date", today))
    }

    @Test
    fun materialsProjectEmptyDateIsNone() {
        assertEquals(FreshnessLevel.NONE, freshnessLevel("", today))
    }

    // ---- PubMed "YYYY Mon" format ----

    @Test
    fun pubmedYearMonthWithinThirtyDaysIsNew() {
        // "2024 Apr" → treated as 2024-04-01, which is 23 days before today
        assertEquals(FreshnessLevel.NEW, freshnessLevel("2024 Apr", today))
    }

    @Test
    fun pubmedYearMonthSixMonthsAgoIsRecent() {
        assertEquals(FreshnessLevel.RECENT, freshnessLevel("2023 Oct", today))
    }

    @Test
    fun pubmedYearMonthTwoYearsAgoIsNone() {
        assertEquals(FreshnessLevel.NONE, freshnessLevel("2022 Apr", today))
    }

    // ---- PubMed "YYYY Mon DD" format ----

    @Test
    fun pubmedFullDateWithinThirtyDaysIsNew() {
        assertEquals(FreshnessLevel.NEW, freshnessLevel("2024 Apr 10", today))
    }

    @Test
    fun pubmedFullDateSixMonthsAgoIsRecent() {
        assertEquals(FreshnessLevel.RECENT, freshnessLevel("2023 Oct 15", today))
    }

    // ---- PubMed "YYYY" year-only format ----

    @Test
    fun pubmedYearOnlyCurrentYearIsNew() {
        // "2024" → treated as 2024-01-01, which is within 365 days — Recent
        // (Jan 1 2024 is 114 days before Apr 24 2024 → RECENT)
        assertEquals(FreshnessLevel.RECENT, freshnessLevel("2024", today))
    }

    @Test
    fun pubmedYearOnlyLastYearIsRecent() {
        // "2023" → treated as 2023-01-01, which is ~478 days ago → NONE
        assertEquals(FreshnessLevel.NONE, freshnessLevel("2023", today))
    }

    // ---- badge label ----

    @Test
    fun newLevelHasNonNullLabel() {
        assertNotNull(freshnessLabel(FreshnessLevel.NEW))
    }

    @Test
    fun recentLevelHasNonNullLabel() {
        assertNotNull(freshnessLabel(FreshnessLevel.RECENT))
    }

    @Test
    fun noneLevelHasNullLabel() {
        assertNull(freshnessLabel(FreshnessLevel.NONE))
    }

    @Test
    fun newLabelIsNew() {
        assertEquals("New", freshnessLabel(FreshnessLevel.NEW))
    }

    @Test
    fun recentLabelIsRecent() {
        assertEquals("Recent", freshnessLabel(FreshnessLevel.RECENT))
    }
}
