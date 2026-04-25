package edu.illinois.cs.cs124.ay2026.project

import android.content.Intent
import android.graphics.Canvas
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar

/** Displays the user's search history with swipe-to-delete and a Clear All option. */
class SearchHistoryActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var emptyState: TextView
    private lateinit var prefs: AppPreferences
    private lateinit var adapter: HistoryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_search_history)
        supportActionBar?.title = getString(R.string.search_history_title)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        prefs = AppPreferences(this)
        recyclerView = findViewById(R.id.history_recycler)
        emptyState = findViewById(R.id.history_empty_state)

        adapter = HistoryAdapter(prefs.searchHistory.toMutableList()) { query ->
            launchSearch(query)
        }
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        attachSwipeToDelete()
        refreshEmptyState()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_search_history, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.action_clear_history) {
            val count = adapter.itemCount
            if (count == 0) return true
            prefs.clearSearchHistory()
            adapter.replaceAll(emptyList())
            refreshEmptyState()
            Snackbar.make(recyclerView, R.string.history_cleared, Snackbar.LENGTH_SHORT).show()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    private fun attachSwipeToDelete() {
        val callback = object : ItemTouchHelper.SimpleCallback(
            0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
        ) {
            override fun onMove(rv: RecyclerView, vh: RecyclerView.ViewHolder,
                                target: RecyclerView.ViewHolder) = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                val removed = adapter.removeAt(position)
                prefs.removeFromHistory(removed)
                refreshEmptyState()

                Snackbar.make(recyclerView, R.string.history_deleted, Snackbar.LENGTH_LONG)
                    .setAction(R.string.history_undo) {
                        prefs.addToHistory(removed)
                        adapter.insertAt(position.coerceAtMost(adapter.itemCount), removed)
                        refreshEmptyState()
                    }
                    .show()
            }

            override fun onChildDraw(
                c: Canvas, recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder, dX: Float, dY: Float,
                actionState: Int, isCurrentlyActive: Boolean
            ) {
                if (actionState == ItemTouchHelper.ACTION_STATE_SWIPE) {
                    val alpha = 1f - (Math.abs(dX) / viewHolder.itemView.width.toFloat())
                    viewHolder.itemView.alpha = alpha
                }
                super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive)
            }
        }
        ItemTouchHelper(callback).attachToRecyclerView(recyclerView)
    }

    private fun refreshEmptyState() {
        val empty = adapter.itemCount == 0
        emptyState.isVisible = empty
        recyclerView.isVisible = !empty
    }

    private fun launchSearch(query: String) {
        prefs.addToHistory(query)
        startActivity(
            Intent(this, SearchResultsActivity::class.java)
                .putExtra(MainActivity.EXTRA_QUERY, query)
        )
    }
}

private class HistoryAdapter(
    private val items: MutableList<String>,
    private val onItemClick: (String) -> Unit
) : RecyclerView.Adapter<HistoryAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_history_entry, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) =
        holder.bind(items[position], onItemClick)

    override fun getItemCount() = items.size

    fun removeAt(position: Int): String {
        val removed = items.removeAt(position)
        notifyItemRemoved(position)
        return removed
    }

    fun insertAt(position: Int, query: String) {
        items.add(position, query)
        notifyItemInserted(position)
    }

    fun replaceAll(newItems: List<String>) {
        val oldSize = items.size
        items.clear()
        notifyItemRangeRemoved(0, oldSize)
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val queryText: TextView = itemView.findViewById(R.id.history_query_text)

        fun bind(query: String, onClick: (String) -> Unit) {
            queryText.text = query
            itemView.setOnClickListener { onClick(query) }
        }
    }
}
