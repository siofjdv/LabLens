package edu.illinois.cs.cs124.ay2026.project

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

/** Home screen — contains the search bar and launches SearchResultsActivity. */
class MainActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_QUERY = "query"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val searchInput = findViewById<TextInputEditText>(R.id.search_input)
        val searchButton = findViewById<MaterialButton>(R.id.search_button)

        searchButton.setOnClickListener { launchSearch(searchInput) }

        searchInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                launchSearch(searchInput)
                true
            } else {
                false
            }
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
            R.id.action_settings -> {
                startActivity(Intent(this, SettingsActivity::class.java))
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun launchSearch(searchInput: TextInputEditText) {
        val query = searchInput.text?.toString()?.trim() ?: ""
        if (query.isEmpty()) {
            searchInput.error = "Enter a search query"
            return
        }

        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(searchInput.windowToken, 0)

        val intent = Intent(this, SearchResultsActivity::class.java)
            .putExtra(EXTRA_QUERY, query)
        startActivity(intent)
    }
}
