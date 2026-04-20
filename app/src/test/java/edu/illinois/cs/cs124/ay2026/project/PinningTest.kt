package edu.illinois.cs.cs124.ay2026.project

import edu.illinois.cs.cs124.ay2026.project.db.SavedItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PinningTest {

    private fun item(
        id: String,
        title: String = "Title $id",
        source: String = "arXiv",
        dateSaved: Long = id.hashCode().toLong(),
        pinned: Boolean = false
    ) = SavedItem(
        id = id,
        title = title,
        authors = "Author",
        abstractText = "",
        publicationDate = "2024-01-01",
        source = source,
        url = "https://example.com/$id",
        dateSaved = dateSaved,
        pinned = pinned
    )

    // ---- pinned items always come first ----

    @Test
    fun pinnedItemAppearsBeforeUnpinnedWithDateSort() {
        val unpinned = item("a", dateSaved = 9000L)  // newer, would normally sort first
        val pinned   = item("b", dateSaved = 1000L, pinned = true)
        val result = applyWithPinning(listOf(unpinned, pinned), SavedItemSortOrder.DATE_SAVED_NEWEST)
        assertEquals("b", result[0].id)
        assertEquals("a", result[1].id)
    }

    @Test
    fun pinnedItemAppearsBeforeUnpinnedWithTitleSort() {
        val unpinned = item("a", title = "Alpha")  // would sort first alphabetically
        val pinned   = item("b", title = "Zinc", pinned = true)
        val result = applyWithPinning(listOf(unpinned, pinned), SavedItemSortOrder.TITLE_AZ)
        assertEquals("b", result[0].id)
        assertEquals("a", result[1].id)
    }

    @Test
    fun pinnedItemAppearsBeforeUnpinnedWithSourceSort() {
        val unpinned = item("a", source = "arXiv")  // would sort first alphabetically
        val pinned   = item("b", source = "PubMed", pinned = true)
        val result = applyWithPinning(listOf(unpinned, pinned), SavedItemSortOrder.SOURCE)
        assertEquals("b", result[0].id)
        assertEquals("a", result[1].id)
    }

    // ---- multiple pinned items are sorted among themselves ----

    @Test
    fun multiplePinnedItemsSortedByTitleAmongThemselves() {
        val pinnedZ = item("z", title = "Zinc",  pinned = true)
        val pinnedA = item("a", title = "Alpha", pinned = true)
        val unpinned = item("m", title = "Mango")
        val result = applyWithPinning(
            listOf(pinnedZ, unpinned, pinnedA), SavedItemSortOrder.TITLE_AZ
        )
        assertEquals(listOf("a", "z", "m"), result.map { it.id })
    }

    @Test
    fun multiplePinnedItemsSortedByDateAmongThemselves() {
        val pinnedOld = item("old", dateSaved = 1000L, pinned = true)
        val pinnedNew = item("new", dateSaved = 3000L, pinned = true)
        val unpinned  = item("mid", dateSaved = 2000L)
        val result = applyWithPinning(
            listOf(pinnedOld, unpinned, pinnedNew), SavedItemSortOrder.DATE_SAVED_NEWEST
        )
        assertEquals(listOf("new", "old", "mid"), result.map { it.id })
    }

    // ---- unpinned items are sorted among themselves ----

    @Test
    fun unpinnedItemsSortedByTitleAfterPinned() {
        val pinned   = item("p", title = "Pinned", pinned = true)
        val unpinnedB = item("b", title = "Banana")
        val unpinnedA = item("a", title = "Apple")
        val result = applyWithPinning(
            listOf(pinned, unpinnedB, unpinnedA), SavedItemSortOrder.TITLE_AZ
        )
        assertEquals("p", result[0].id)
        assertEquals("Apple",  result[1].title)
        assertEquals("Banana", result[2].title)
    }

    // ---- edge cases ----

    @Test
    fun emptyListReturnsEmpty() {
        assertTrue(applyWithPinning(emptyList(), SavedItemSortOrder.TITLE_AZ).isEmpty())
    }

    @Test
    fun allPinnedSortedNormally() {
        val items = listOf(
            item("z", title = "Zinc",  pinned = true),
            item("a", title = "Alpha", pinned = true)
        )
        val result = applyWithPinning(items, SavedItemSortOrder.TITLE_AZ)
        assertEquals(listOf("a", "z"), result.map { it.id })
    }

    @Test
    fun noPinnedSameAsRegularSort() {
        val items = listOf(
            item("z", title = "Zinc"),
            item("a", title = "Apple"),
            item("m", title = "Mango")
        )
        val expected = SavedItemSortOrder.TITLE_AZ.apply(items)
        assertEquals(expected, applyWithPinning(items, SavedItemSortOrder.TITLE_AZ))
    }

    @Test
    fun singlePinnedItemReturnsFirst() {
        val result = applyWithPinning(listOf(item("x", pinned = true)), SavedItemSortOrder.TITLE_AZ)
        assertEquals("x", result[0].id)
    }
}
