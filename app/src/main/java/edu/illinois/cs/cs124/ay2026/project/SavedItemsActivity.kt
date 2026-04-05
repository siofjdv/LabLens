package edu.illinois.cs.cs124.ay2026.project

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import edu.illinois.cs.cs124.ay2026.project.db.AppDatabase
import edu.illinois.cs.cs124.ay2026.project.db.SavedItem
import java.util.concurrent.Executors

/** Displays the user's saved search results. */
class SavedItemsActivity : AppCompatActivity() {

    private val executor = Executors.newSingleThreadExecutor()
    private lateinit var recyclerView: RecyclerView
    private lateinit var emptyState: View
    private var clearAllItem: MenuItem? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_saved_items)

        supportActionBar?.let {
            it.title = getString(R.string.saved_items_title)
            it.setDisplayHomeAsUpEnabled(true)
        }

        recyclerView = findViewById(R.id.saved_recycler)
        emptyState = findViewById(R.id.saved_empty_state)
        recyclerView.layoutManager = LinearLayoutManager(this)

        loadSavedItems()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_saved_items, menu)
        clearAllItem = menu.findItem(R.id.action_clear_all)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.action_clear_all) {
            showClearAllDialog()
            return true
        }
        return super.onOptionsItemSelected(item)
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
                recyclerView.adapter = null
                recyclerView.isVisible = false
                emptyState.isVisible = true
                clearAllItem?.isEnabled = false
            }
        }
    }

    private fun loadSavedItems() {
        val dao = AppDatabase.getInstance(this).savedItemDao()
        executor.execute {
            val items = dao.getAll()
            runOnUiThread {
                val hasItems = items.isNotEmpty()
                clearAllItem?.isEnabled = hasItems
                if (!hasItems) {
                    emptyState.isVisible = true
                    recyclerView.isVisible = false
                } else {
                    emptyState.isVisible = false
                    recyclerView.isVisible = true
                    recyclerView.adapter = SavedItemsAdapter(items) { item -> openDetail(item) }
                }
            }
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
