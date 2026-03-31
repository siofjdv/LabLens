package edu.illinois.cs.cs124.ay2026.project

import android.content.Intent
import android.os.Bundle
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import edu.illinois.cs.cs124.ay2026.project.api.SearchManager
import edu.illinois.cs.cs124.ay2026.project.model.SearchResult
import okhttp3.OkHttpClient
import java.util.concurrent.Executors

/** Displays ranked search results from all active sources. */
class SearchResultsActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_RESULT = "search_result"
    }

    private lateinit var progressBar: ProgressBar
    private lateinit var emptyState: TextView
    private lateinit var recyclerView: RecyclerView

    private val executor = Executors.newSingleThreadExecutor()
    private lateinit var searchManager: SearchManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_search_results)

        progressBar = findViewById(R.id.progress_bar)
        emptyState = findViewById(R.id.empty_state)
        recyclerView = findViewById(R.id.results_recycler)
        recyclerView.layoutManager = LinearLayoutManager(this)

        searchManager = SearchManager(OkHttpClient(), BuildConfig.MATERIALS_PROJECT_API_KEY)

        val query = intent.getStringExtra(MainActivity.EXTRA_QUERY) ?: ""
        supportActionBar?.let {
            it.title = query
            it.setDisplayHomeAsUpEnabled(true)
        }

        runSearch(query)
    }

    private fun runSearch(query: String) {
        showLoading()
        executor.execute {
            val searchResults = searchManager.search(query)
            runOnUiThread {
                hideLoading()
                if (searchResults.results.isEmpty()) {
                    emptyState.isVisible = true
                } else {
                    recyclerView.adapter = SearchResultsAdapter(searchResults.results) { result ->
                        openDetail(result)
                    }
                }
                if (searchResults.hasErrors()) {
                    val msg = "Some sources failed: ${searchResults.errors.joinToString(", ")}"
                    Snackbar.make(recyclerView, msg, Snackbar.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun openDetail(result: SearchResult) {
        val intent = Intent(this, DetailActivity::class.java).apply {
            putExtra(DetailActivity.EXTRA_ID, result.id)
            putExtra(DetailActivity.EXTRA_TITLE, result.title)
            putExtra(DetailActivity.EXTRA_AUTHORS, result.authors)
            putExtra(DetailActivity.EXTRA_ABSTRACT, result.abstractText)
            putExtra(DetailActivity.EXTRA_DATE, result.publicationDate)
            putExtra(DetailActivity.EXTRA_SOURCE, result.sourceLabel)
            putExtra(DetailActivity.EXTRA_URL, result.url)
        }
        startActivity(intent)
    }

    private fun showLoading() {
        progressBar.isVisible = true
        recyclerView.isVisible = false
        emptyState.isVisible = false
    }

    private fun hideLoading() {
        progressBar.isVisible = false
        recyclerView.isVisible = true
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
