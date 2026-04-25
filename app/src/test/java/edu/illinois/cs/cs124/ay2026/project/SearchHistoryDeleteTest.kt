package edu.illinois.cs.cs124.ay2026.project

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchHistoryDeleteTest {

    // ---- deleteHistoryEntry ----

    @Test
    fun deleteEntryThatExistsRemovesIt() {
        val history = listOf("graphene", "polymer", "carbon")
        val result = deleteHistoryEntry(history, "polymer")
        assertFalse(result.contains("polymer"))
    }

    @Test
    fun deleteEntryReducesSizeByOne() {
        val history = listOf("graphene", "polymer", "carbon")
        val result = deleteHistoryEntry(history, "polymer")
        assertEquals(2, result.size)
    }

    @Test
    fun deleteEntryPreservesRemainingOrder() {
        val history = listOf("graphene", "polymer", "carbon")
        val result = deleteHistoryEntry(history, "polymer")
        assertEquals(listOf("graphene", "carbon"), result)
    }

    @Test
    fun deleteFirstEntryPreservesRest() {
        val history = listOf("graphene", "polymer", "carbon")
        val result = deleteHistoryEntry(history, "graphene")
        assertEquals(listOf("polymer", "carbon"), result)
    }

    @Test
    fun deleteLastEntryPreservesRest() {
        val history = listOf("graphene", "polymer", "carbon")
        val result = deleteHistoryEntry(history, "carbon")
        assertEquals(listOf("graphene", "polymer"), result)
    }

    @Test
    fun deleteNonExistentEntryLeavesListUnchanged() {
        val history = listOf("graphene", "polymer")
        val result = deleteHistoryEntry(history, "carbon")
        assertEquals(history, result)
    }

    @Test
    fun deleteFromEmptyListReturnsEmpty() {
        val result = deleteHistoryEntry(emptyList(), "graphene")
        assertTrue(result.isEmpty())
    }

    @Test
    fun deleteSingleItemListReturnsEmpty() {
        val result = deleteHistoryEntry(listOf("graphene"), "graphene")
        assertTrue(result.isEmpty())
    }

    @Test
    fun deleteIsCaseSensitive() {
        val history = listOf("Graphene", "polymer")
        val result = deleteHistoryEntry(history, "graphene")
        // "graphene" (lowercase) is not in history — list should be unchanged
        assertEquals(history, result)
    }

    // ---- clearHistory ----

    @Test
    fun clearHistoryReturnsEmpty() {
        val history = listOf("graphene", "polymer", "carbon")
        assertTrue(clearHistory(history).isEmpty())
    }

    @Test
    fun clearEmptyHistoryReturnsEmpty() {
        assertTrue(clearHistory(emptyList()).isEmpty())
    }

    @Test
    fun clearHistoryWithSingleItemReturnsEmpty() {
        assertTrue(clearHistory(listOf("graphene")).isEmpty())
    }

    @Test
    fun clearDoesNotMutateOriginalList() {
        val history = mutableListOf("graphene", "polymer")
        clearHistory(history)
        assertEquals(2, history.size)
    }
}
