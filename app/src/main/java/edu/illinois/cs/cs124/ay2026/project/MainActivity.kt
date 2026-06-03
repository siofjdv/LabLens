package edu.illinois.cs.cs124.ay2026.project

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuItem
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.ArrayAdapter
import android.widget.Filter
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.MaterialAutoCompleteTextView

/** Home screen — contains the search bar and launches SearchResultsActivity. */
class MainActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_QUERY = "query"
    }

    private lateinit var searchInput: MaterialAutoCompleteTextView
    private lateinit var prefs: AppPreferences
    private lateinit var suggestionAdapter: ArrayAdapter<String>
    private lateinit var recentlyViewedSection: LinearLayout
    private lateinit var recentlyViewedChips: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        prefs = AppPreferences(this)
        searchInput = findViewById(R.id.search_input)
        recentlyViewedSection = findViewById(R.id.recently_viewed_section)
        recentlyViewedChips = findViewById(R.id.recently_viewed_chips)
        val searchButton = findViewById<MaterialButton>(R.id.search_button)

        // PassthroughArrayAdapter disables ArrayAdapter's built-in prefix filter so we can
        // control exactly which items are shown via filterSuggestions().
        suggestionAdapter = PassthroughArrayAdapter(this, R.layout.item_search_suggestion, R.id.suggestion_text)
        searchInput.setAdapter(suggestionAdapter)
        // Show dropdown as soon as the field is focused, even if it's empty
        searchInput.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus && suggestionAdapter.count > 0) {
                searchInput.showDropDown()
            }
        }
        searchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) {
                val filtered = filterSuggestions(prefs.searchHistory, s?.toString() ?: "")
                suggestionAdapter.clear()
                suggestionAdapter.addAll(filtered)
                if (filtered.isNotEmpty()) searchInput.showDropDown()
            }
        })
        // Tapping a suggestion immediately launches the search.
        // The TextWatcher fires before this listener (AutoCompleteTextView fills the field first),
        // so the adapter may have been cleared/repopulated and `position` can be stale.
        // Fall back to the text already in the field when the position is out of bounds.
        searchInput.setOnItemClickListener { _, _, position, _ ->
            val query = if (position < suggestionAdapter.count) {
                suggestionAdapter.getItem(position)
            } else {
                searchInput.text?.toString()?.trim()?.takeIf { it.isNotEmpty() }
            } ?: return@setOnItemClickListener
            searchInput.setText(query)
            searchInput.setSelection(query.length)
            launchSearch()
        }

        searchButton.setOnClickListener { launchSearch() }

        searchInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                launchSearch()
                true
            } else {
                false
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refreshSuggestions()
        refreshRecentlyViewed()
    }

    private fun refreshRecentlyViewed() {
        val history = prefs.recentlyViewed
        recentlyViewedSection.isVisible = history.isNotEmpty()
        if (history.isEmpty()) return

        recentlyViewedChips.removeAllViews()
        val inflater = LayoutInflater.from(this)
        history.forEach { item ->
            val card = inflater.inflate(R.layout.item_recently_viewed, recentlyViewedChips, false)
            card.findViewById<TextView>(R.id.rv_source).text = item.source
            card.findViewById<TextView>(R.id.rv_title).text = item.title
            card.setOnClickListener {
                startActivity(
                    Intent(this, DetailActivity::class.java).apply {
                        putExtra(DetailActivity.EXTRA_ID, item.id)
                        putExtra(DetailActivity.EXTRA_TITLE, item.title)
                        putExtra(DetailActivity.EXTRA_AUTHORS, item.authors)
                        putExtra(DetailActivity.EXTRA_ABSTRACT, item.abstractText)
                        putExtra(DetailActivity.EXTRA_DATE, item.publicationDate)
                        putExtra(DetailActivity.EXTRA_SOURCE, item.source)
                        putExtra(DetailActivity.EXTRA_URL, item.url)
                    }
                )
            }
            recentlyViewedChips.addView(card)
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_saved_items -> {
                startActivity(Intent(this, SavedItemsActivity::class.java))
                true
            }
            R.id.action_search_history -> {
                startActivity(Intent(this, SearchHistoryActivity::class.java))
                true
            }
            R.id.action_settings -> {
                startActivity(Intent(this, SettingsActivity::class.java))
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun refreshSuggestions() {
        val history = prefs.searchHistory
        suggestionAdapter.clear()
        suggestionAdapter.addAll(history)
        suggestionAdapter.notifyDataSetChanged()
    }

    private fun launchSearch() {
        val query = searchInput.text?.toString()?.trim() ?: ""
        if (query.isEmpty()) {
            searchInput.error = "Enter a search query"
            return
        }

        prefs.addToHistory(query)

        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(searchInput.windowToken, 0)
        searchInput.dismissDropDown()

        startActivity(
            Intent(this, SearchResultsActivity::class.java)
                .putExtra(EXTRA_QUERY, query)
        )
    }
}

/**
 * ArrayAdapter whose [getFilter] returns a no-op filter so the adapter never hides items
 * on its own. We manage the item list directly via [filterSuggestions] in a TextWatcher.
 */
private class PassthroughArrayAdapter(context: Context, resource: Int, textViewResourceId: Int) :
    ArrayAdapter<String>(context, resource, textViewResourceId, mutableListOf()) {

    private val passthroughFilter = object : Filter() {
        override fun performFiltering(constraint: CharSequence?) = FilterResults()
        override fun publishResults(constraint: CharSequence?, results: FilterResults?) = Unit
    }

    override fun getFilter(): Filter = passthroughFilter
}
