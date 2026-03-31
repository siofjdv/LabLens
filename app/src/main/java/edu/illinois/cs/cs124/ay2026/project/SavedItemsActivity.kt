package edu.illinois.cs.cs124.ay2026.project

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import edu.illinois.cs.cs124.ay2026.project.db.AppDatabase
import edu.illinois.cs.cs124.ay2026.project.db.SavedItem
import java.util.concurrent.Executors

/** Displays the user's saved search results. */
class SavedItemsActivity : AppCompatActivity() {

    private val executor = Executors.newSingleThreadExecutor()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_saved_items)

        supportActionBar?.let {
            it.title = getString(R.string.saved_items_title)
            it.setDisplayHomeAsUpEnabled(true)
        }

        val recyclerView = findViewById<RecyclerView>(R.id.saved_recycler)
        val emptyState = findViewById<TextView>(R.id.saved_empty_state)
        recyclerView.layoutManager = LinearLayoutManager(this)

        loadSavedItems(recyclerView, emptyState)
    }

    private fun loadSavedItems(recyclerView: RecyclerView, emptyState: TextView) {
        val dao = AppDatabase.getInstance(this).savedItemDao()
        executor.execute {
            val items = dao.getAll()
            runOnUiThread {
                if (items.isEmpty()) {
                    emptyState.isVisible = true
                    recyclerView.isVisible = false
                } else {
                    recyclerView.adapter = SavedItemsAdapter(items) { item ->
                        openDetail(item)
                    }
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
        // Refresh the list in case the user unsaved an item from DetailActivity
        val recyclerView = findViewById<RecyclerView>(R.id.saved_recycler)
        val emptyState = findViewById<TextView>(R.id.saved_empty_state)
        recyclerView.adapter = null
        emptyState.isVisible = false
        recyclerView.isVisible = true
        loadSavedItems(recyclerView, emptyState)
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
