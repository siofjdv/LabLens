package edu.illinois.cs.cs124.ay2026.project

import edu.illinois.cs.cs124.ay2026.project.db.SavedItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SavedItemSearchTest {

    private fun item(
        id: String,
        title: String = "Default Title",
        authors: String = "Default Author"
    ) = SavedItem(
        id = id,
        title = title,
        authors = authors,
        abstractText = "Abstract",
        publicationDate = "2024-01-01",
        source = "arXiv",
        url = "https://example.com/$id"
    )

    @Test
    fun emptyQueryReturnsAllItems() {
        val items = listOf(item("1", "Quantum Physics"), item("2", "Cell Biology"))
        assertEquals(items, searchSavedItems(items, ""))
    }

    @Test
    fun blankQueryReturnsAllItems() {
        val items = listOf(item("1", "Quantum Physics"), item("2", "Cell Biology"))
        assertEquals(items, searchSavedItems(items, "   "))
    }

    @Test
    fun emptyListReturnsEmpty() {
        assertEquals(emptyList<SavedItem>(), searchSavedItems(emptyList(), "quantum"))
    }

    @Test
    fun matchesTitleCaseInsensitive() {
        val items = listOf(item("1", title = "Quantum Computing"))
        assertEquals(1, searchSavedItems(items, "quantum").size)
        assertEquals(1, searchSavedItems(items, "QUANTUM").size)
        assertEquals(1, searchSavedItems(items, "Quantum").size)
    }

    @Test
    fun matchesPartialTitle() {
        val items = listOf(item("1", title = "Advances in Machine Learning"))
        assertEquals(1, searchSavedItems(items, "machine").size)
    }

    @Test
    fun matchesAuthorsCaseInsensitive() {
        val items = listOf(item("1", authors = "Feynman, Richard"))
        assertEquals(1, searchSavedItems(items, "feynman").size)
        assertEquals(1, searchSavedItems(items, "FEYNMAN").size)
    }

    @Test
    fun matchesPartialAuthorName() {
        val items = listOf(item("1", authors = "Einstein, Albert; Bohr, Niels"))
        assertEquals(1, searchSavedItems(items, "bohr").size)
    }

    @Test
    fun noMatchReturnsEmpty() {
        val items = listOf(item("1", title = "Quantum Physics", authors = "Bohr, Niels"))
        assertTrue(searchSavedItems(items, "genomics").isEmpty())
    }

    @Test
    fun onlyMatchingItemsReturned() {
        val match = item("1", title = "Quantum Gravity")
        val noMatch = item("2", title = "Cell Signaling")
        val result = searchSavedItems(listOf(match, noMatch), "quantum")
        assertEquals(listOf(match), result)
    }

    @Test
    fun multipleMatchesAllReturned() {
        val items = listOf(
            item("1", title = "Quantum Computing"),
            item("2", title = "Quantum Gravity"),
            item("3", title = "Cell Biology")
        )
        assertEquals(2, searchSavedItems(items, "quantum").size)
    }

    @Test
    fun authorMatchIncludedEvenWhenTitleDoesNotMatch() {
        val item = item("1", title = "Unrelated Title", authors = "Smith, John")
        assertEquals(1, searchSavedItems(listOf(item), "smith").size)
    }

    @Test
    fun titleMatchIncludedEvenWhenAuthorsDoNotMatch() {
        val item = item("1", title = "Protein Folding", authors = "Jones, Alice")
        assertEquals(1, searchSavedItems(listOf(item), "protein").size)
    }
}
