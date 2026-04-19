package edu.illinois.cs.cs124.ay2026.project

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FontSizePreferenceTest {

    // ---- ordering: Small < Medium < Large ----

    @Test
    fun listTitleSizesAreOrdered() {
        assertTrue(listTitleTextSizeSp(FontSizePreference.SMALL)
                < listTitleTextSizeSp(FontSizePreference.MEDIUM))
        assertTrue(listTitleTextSizeSp(FontSizePreference.MEDIUM)
                < listTitleTextSizeSp(FontSizePreference.LARGE))
    }

    @Test
    fun listAbstractSizesAreOrdered() {
        assertTrue(listAbstractTextSizeSp(FontSizePreference.SMALL)
                < listAbstractTextSizeSp(FontSizePreference.MEDIUM))
        assertTrue(listAbstractTextSizeSp(FontSizePreference.MEDIUM)
                < listAbstractTextSizeSp(FontSizePreference.LARGE))
    }

    @Test
    fun detailTitleSizesAreOrdered() {
        assertTrue(detailTitleTextSizeSp(FontSizePreference.SMALL)
                < detailTitleTextSizeSp(FontSizePreference.MEDIUM))
        assertTrue(detailTitleTextSizeSp(FontSizePreference.MEDIUM)
                < detailTitleTextSizeSp(FontSizePreference.LARGE))
    }

    @Test
    fun detailAbstractSizesAreOrdered() {
        assertTrue(detailAbstractTextSizeSp(FontSizePreference.SMALL)
                < detailAbstractTextSizeSp(FontSizePreference.MEDIUM))
        assertTrue(detailAbstractTextSizeSp(FontSizePreference.MEDIUM)
                < detailAbstractTextSizeSp(FontSizePreference.LARGE))
    }

    // ---- Medium matches the current layout defaults ----

    @Test
    fun listTitleMediumMatchesLayoutDefault() {
        // item_search_result.xml has result_title at 15sp
        assertEquals(15f, listTitleTextSizeSp(FontSizePreference.MEDIUM))
    }

    @Test
    fun listAbstractMediumMatchesLayoutDefault() {
        // item_search_result.xml has result_abstract at 13sp
        assertEquals(13f, listAbstractTextSizeSp(FontSizePreference.MEDIUM))
    }

    @Test
    fun detailTitleMediumMatchesLayoutDefault() {
        // activity_detail.xml has detail_title at 20sp
        assertEquals(20f, detailTitleTextSizeSp(FontSizePreference.MEDIUM))
    }

    @Test
    fun detailAbstractMediumMatchesLayoutDefault() {
        // activity_detail.xml has detail_abstract at 16sp
        assertEquals(16f, detailAbstractTextSizeSp(FontSizePreference.MEDIUM))
    }

    // ---- all sizes are positive ----

    @Test
    fun allSizesArePositive() {
        for (pref in FontSizePreference.entries) {
            assertTrue(listTitleTextSizeSp(pref) > 0f)
            assertTrue(listAbstractTextSizeSp(pref) > 0f)
            assertTrue(detailTitleTextSizeSp(pref) > 0f)
            assertTrue(detailAbstractTextSizeSp(pref) > 0f)
        }
    }

    // ---- Large is meaningfully bigger, Small is meaningfully smaller ----

    @Test
    fun largeTitleIsAtLeastTwoSpBiggerThanMedium() {
        assertTrue(listTitleTextSizeSp(FontSizePreference.LARGE)
                >= listTitleTextSizeSp(FontSizePreference.MEDIUM) + 2f)
        assertTrue(detailTitleTextSizeSp(FontSizePreference.LARGE)
                >= detailTitleTextSizeSp(FontSizePreference.MEDIUM) + 2f)
    }

    @Test
    fun smallTitleIsAtLeastTwoSpSmallerThanMedium() {
        assertTrue(listTitleTextSizeSp(FontSizePreference.MEDIUM)
                >= listTitleTextSizeSp(FontSizePreference.SMALL) + 2f)
        assertTrue(detailTitleTextSizeSp(FontSizePreference.MEDIUM)
                >= detailTitleTextSizeSp(FontSizePreference.SMALL) + 2f)
    }
}
