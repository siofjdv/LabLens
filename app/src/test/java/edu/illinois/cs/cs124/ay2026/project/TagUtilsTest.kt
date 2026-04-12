package edu.illinois.cs.cs124.ay2026.project

import edu.illinois.cs.cs124.ay2026.project.db.SavedItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TagUtilsTest {

    private fun item(id: String, tags: String) = SavedItem(
        id = id, title = "T", authors = "", abstractText = "",
        publicationDate = "", source = "arXiv", url = "", tags = tags
    )

    // ---- parseTags ----

    @Test
    fun parseEmptyStringReturnsEmptyList() {
        assertEquals(emptyList<String>(), parseTags(""))
    }

    @Test
    fun parseBlankStringReturnsEmptyList() {
        assertEquals(emptyList<String>(), parseTags("   "))
    }

    @Test
    fun parseSingleTag() {
        assertEquals(listOf("to read"), parseTags("to read"))
    }

    @Test
    fun parseMultipleTags() {
        assertEquals(listOf("important", "thesis", "to read"), parseTags("important,thesis,to read"))
    }

    @Test
    fun parseTrimsWhitespaceAroundTags() {
        assertEquals(listOf("important", "thesis"), parseTags("  important ,  thesis  "))
    }

    @Test
    fun parseFiltersBlankEntries() {
        assertEquals(listOf("important", "thesis"), parseTags("important,,thesis,"))
    }

    @Test
    fun parseDeduplicatesTags() {
        assertEquals(listOf("important"), parseTags("important,important,important"))
    }

    @Test
    fun parseLowercasesTags() {
        assertEquals(listOf("important"), parseTags("IMPORTANT"))
    }

    @Test
    fun parseSortsTags() {
        assertEquals(listOf("a", "b", "c"), parseTags("c,b,a"))
    }

    // ---- serializeTags ----

    @Test
    fun serializeEmptyListReturnsEmpty() {
        assertEquals("", serializeTags(emptyList()))
    }

    @Test
    fun serializeSingleTag() {
        assertEquals("to read", serializeTags(listOf("to read")))
    }

    @Test
    fun serializeMultipleTagsCommaDelimited() {
        assertEquals("important,thesis,to read", serializeTags(listOf("important", "thesis", "to read")))
    }

    @Test
    fun parseAndSerializeRoundTrip() {
        val original = "important,thesis,to read"
        assertEquals(original, serializeTags(parseTags(original)))
    }

    // ---- filterByTag ----

    @Test
    fun filterByTagEmptyItemsReturnsEmpty() {
        assertEquals(emptyList<SavedItem>(), filterByTag(emptyList(), "important"))
    }

    @Test
    fun filterByTagNoMatchReturnsEmpty() {
        val items = listOf(item("a", "thesis"), item("b", "to read"))
        assertEquals(emptyList<SavedItem>(), filterByTag(items, "important"))
    }

    @Test
    fun filterByTagReturnsMatchingItems() {
        val match1 = item("a", "important,thesis")
        val match2 = item("b", "important")
        val noMatch = item("c", "thesis")
        val result = filterByTag(listOf(match1, match2, noMatch), "important")
        assertEquals(listOf(match1, match2), result)
    }

    @Test
    fun filterByTagDoesNotMatchSubstring() {
        val items = listOf(item("a", "importantly"))
        assertTrue(filterByTag(items, "important").isEmpty())
    }

    @Test
    fun filterByTagEmptyTagReturnsAllItems() {
        val items = listOf(item("a", "thesis"), item("b", "to read"))
        assertEquals(items, filterByTag(items, ""))
    }

    // ---- allTags ----

    @Test
    fun allTagsEmptyItemsReturnsEmpty() {
        assertEquals(emptyList<String>(), allTags(emptyList()))
    }

    @Test
    fun allTagsItemsWithNoTagsReturnsEmpty() {
        val items = listOf(item("a", ""), item("b", ""))
        assertEquals(emptyList<String>(), allTags(items))
    }

    @Test
    fun allTagsReturnsSortedUniqueTags() {
        val items = listOf(
            item("a", "thesis,important"),
            item("b", "important,to read"),
            item("c", "thesis")
        )
        assertEquals(listOf("important", "thesis", "to read"), allTags(items))
    }

    @Test
    fun allTagsDeduplicatesAcrossItems() {
        val items = listOf(item("a", "important"), item("b", "important"))
        assertEquals(listOf("important"), allTags(items))
    }

    // ---- filterByTag is case-insensitive ----

    @Test
    fun filterByTagIsCaseInsensitive() {
        val items = listOf(item("a", "important"))
        assertFalse(filterByTag(items, "IMPORTANT").isEmpty())
    }
}
