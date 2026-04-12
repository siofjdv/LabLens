package edu.illinois.cs.cs124.ay2026.project

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.HorizontalScrollView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import edu.illinois.cs.cs124.ay2026.project.db.AppDatabase
import edu.illinois.cs.cs124.ay2026.project.db.SavedItem
import java.util.concurrent.Executors

/** Displays the user's saved search results. */
class SavedItemsActivity : AppCompatActivity() {

    private val executor = Executors.newSingleThreadExecutor()
    private lateinit var recyclerView: RecyclerView
    private lateinit var emptyState: View
    private lateinit var tagFilterBar: HorizontalScrollView
    private lateinit var tagFilterChips: ChipGroup
    private lateinit var searchInput: TextInputEditText
    private var clearAllItem: MenuItem? = null
    private var activeTagFilter: String = ""
    private var currentSearchQuery: String = ""
    private var currentSortOrder: SavedItemSortOrder = SavedItemSortOrder.DATE_SAVED_NEWEST
    private var allItems: List<SavedItem> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_saved_items)

        supportActionBar?.let {
            it.title = getString(R.string.saved_items_title)
            it.setDisplayHomeAsUpEnabled(true)
        }

        recyclerView = findViewById(R.id.saved_recycler)
        emptyState = findViewById(R.id.saved_empty_state)
        tagFilterBar = findViewById(R.id.tag_filter_bar)
        tagFilterChips = findViewById(R.id.tag_filter_chips)
        searchInput = findViewById(R.id.saved_search_input)
        recyclerView.layoutManager = LinearLayoutManager(this)

        searchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) {
                currentSearchQuery = s?.toString() ?: ""
                applyFilters()
            }
        })

        loadSavedItems()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_saved_items, menu)
        clearAllItem = menu.findItem(R.id.action_clear_all)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_sort -> { showSortDialog(); true }
            R.id.action_clear_all -> { showClearAllDialog(); true }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun showSortDialog() {
        val options = arrayOf(
            getString(R.string.saved_sort_date_saved),
            getString(R.string.saved_sort_title_az),
            getString(R.string.saved_sort_source)
        )
        val currentIndex = currentSortOrder.ordinal
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.saved_sort_label)
            .setSingleChoiceItems(options, currentIndex) { dialog, which ->
                currentSortOrder = SavedItemSortOrder.entries[which]
                applyFilters()
                dialog.dismiss()
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun showClearAllDialog() {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.clear_all_confirm_title)
            .setMessage(R.string.clear_all_confirm_message)
            .setPositiveButton(R.string.clear_all_confirm_button) { _, _ -> clearAll() }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun clearAll() {
        val dao = AppDatabase.getInstance(this).savedItemDao()
        executor.execute {
            dao.deleteAll()
            runOnUiThread {
                allItems = emptyList()
                activeTagFilter = ""
                currentSearchQuery = ""
                searchInput.text?.clear()
                recyclerView.adapter = null
                recyclerView.isVisible = false
                emptyState.isVisible = true
                tagFilterBar.isVisible = false
                clearAllItem?.isEnabled = false
            }
        }
    }

    private fun loadSavedItems() {
        val dao = AppDatabase.getInstance(this).savedItemDao()
        executor.execute {
            val items = dao.getAll()
            runOnUiThread {
                allItems = items
                clearAllItem?.isEnabled = items.isNotEmpty()
                rebuildTagFilterBar(allTags(items))
                applyFilters()
            }
        }
    }

    private fun rebuildTagFilterBar(tags: List<String>) {
        tagFilterChips.removeAllViews()
        if (tags.isEmpty()) { tagFilterBar.isVisible = false; return }
        tagFilterBar.isVisible = true

        val allChip = Chip(this).apply {
            text = getString(R.string.tag_filter_all)
            isCheckable = true
            isChecked = activeTagFilter.isEmpty()
        }
        allChip.setOnClickListener { activeTagFilter = ""; allChip.isChecked = true; applyFilters() }
        tagFilterChips.addView(allChip)

        tags.forEach { tag ->
            val chip = Chip(this).apply {
                text = tag
                isCheckable = true
                isChecked = activeTagFilter == tag
            }
            chip.setOnClickListener {
                activeTagFilter = tag
                for (i in 0 until tagFilterChips.childCount) {
                    (tagFilterChips.getChildAt(i) as? Chip)?.isChecked = false
                }
                chip.isChecked = true
                applyFilters()
            }
            tagFilterChips.addView(chip)
        }
    }

    private fun applyFilters() {
        val filtered = currentSortOrder.apply(
            searchSavedItems(filterByTag(allItems, activeTagFilter), currentSearchQuery)
        )
        if (filtered.isEmpty()) {
            emptyState.isVisible = true
            recyclerView.isVisible = false
        } else {
            emptyState.isVisible = false
            recyclerView.isVisible = true
            recyclerView.adapter = SavedItemsAdapter(filtered) { item -> openDetail(item) }
        }
    }

    private fun openDetail(item: SavedItem) {
        val intent = Intent(this, DetailActivity::class.java).apply {
            putExtra(DetailActivity.EXTRA_ID, item.id)
            putExtra(DetailActivity.EXTRA_TITLE, item.title)
            putExtra(DetailActivity.EXTRA_AUTHORS, item.authors)
            putExtra(DetailActivity.EXTRA_ABSTRACT, item.abstractText)
            putExtra(DetailActivity.EXTRA_DATE, item.publicationDate)
            putExtra(DetailActivity.EXTRA_SOURCE, item.source)
            putExtra(DetailActivity.EXTRA_URL, item.url)
        }
        startActivity(intent)
    }

    override fun onResume() {
        super.onResume()
        // Refresh in case the user unsaved an item from DetailActivity
        recyclerView.adapter = null
        emptyState.isVisible = false
        recyclerView.isVisible = true
        loadSavedItems()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    override fun onDestroy() {
        super.onDestroy()
        executor.shutdownNow()
    }
}
