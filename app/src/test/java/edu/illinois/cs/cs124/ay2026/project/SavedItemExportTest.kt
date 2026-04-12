package edu.illinois.cs.cs124.ay2026.project

import edu.illinois.cs.cs124.ay2026.project.db.SavedItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SavedItemExportTest {

    private fun item(
        id: String = "1",
        title: String = "Test Title",
        authors: String = "Smith, J.",
        publicationDate: String = "2024-01-01",
        source: String = "arXiv",
        note: String = ""
    ) = SavedItem(
        id = id,
        title = title,
        authors = authors,
        abstractText = "Abstract text",
        publicationDate = publicationDate,
        source = source,
        url = "https://example.com/$id",
        note = note
    )

    @Test
    fun exportEmptyListReturnsEmptyString() {
        assertEquals("", exportSavedItems(emptyList()))
    }

    @Test
    fun exportSingleItemContainsTitle() {
        val output = exportSavedItems(listOf(item(title = "Quantum Computing Review")))
        assertTrue(output.contains("Quantum Computing Review"))
    }

    @Test
    fun exportSingleItemContainsAuthors() {
        val output = exportSavedItems(listOf(item(authors = "Feynman, R.; Shor, P.")))
        assertTrue(output.contains("Feynman, R.; Shor, P."))
    }

    @Test
    fun exportSingleItemContainsDate() {
        val output = exportSavedItems(listOf(item(publicationDate = "2023-06-15")))
        assertTrue(output.contains("2023-06-15"))
    }

    @Test
    fun exportSingleItemContainsSource() {
        val output = exportSavedItems(listOf(item(source = "PubMed")))
        assertTrue(output.contains("PubMed"))
    }

    @Test
    fun exportSingleItemContainsNoteWhenPresent() {
        val output = exportSavedItems(listOf(item(note = "Read for literature review")))
        assertTrue(output.contains("Read for literature review"))
    }

    @Test
    fun exportSingleItemOmitsNoteLineWhenEmpty() {
        val output = exportSavedItems(listOf(item(note = "")))
        assertTrue(!output.contains("Notes:"))
    }

    @Test
    fun exportMultipleItemsAreAllPresent() {
        val items = listOf(
            item(id = "1", title = "First Paper"),
            item(id = "2", title = "Second Paper"),
            item(id = "3", title = "Third Paper")
        )
        val output = exportSavedItems(items)
        assertTrue(output.contains("First Paper"))
        assertTrue(output.contains("Second Paper"))
        assertTrue(output.contains("Third Paper"))
    }

    @Test
    fun exportMultipleItemsAreSeparated() {
        val items = listOf(
            item(id = "1", title = "First Paper"),
            item(id = "2", title = "Second Paper")
        )
        val output = exportSavedItems(items)
        // Items should be separated by a blank line or separator
        val firstIndex = output.indexOf("First Paper")
        val secondIndex = output.indexOf("Second Paper")
        // There should be content between them (separator)
        assertTrue(secondIndex > firstIndex + "First Paper".length)
    }

    @Test
    fun exportFormatLabelsFields() {
        val output = exportSavedItems(listOf(item()))
        assertTrue(output.contains("Title:"))
        assertTrue(output.contains("Authors:"))
        assertTrue(output.contains("Date:"))
        assertTrue(output.contains("Source:"))
    }

    @Test
    fun exportWithNoteIncludesNoteLabel() {
        val output = exportSavedItems(listOf(item(note = "Important findings")))
        assertTrue(output.contains("Notes:"))
        assertTrue(output.contains("Important findings"))
    }
}
