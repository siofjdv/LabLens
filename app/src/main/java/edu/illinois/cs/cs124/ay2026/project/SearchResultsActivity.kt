package edu.illinois.cs.cs124.ay2026.project

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText
import com.google.gson.Gson
import edu.illinois.cs.cs124.ay2026.project.api.SearchManager
import edu.illinois.cs.cs124.ay2026.project.model.SearchResult
import okhttp3.OkHttpClient
import java.util.concurrent.Executors

private val SOURCE_DISPLAY_NAMES = mapOf(
    "ARXIV" to "arXiv", "PUBMED" to "PubMed", "MATERIALS_PROJECT" to "Materials Project"
)

enum class SortOrder {
    RELEVANCE,
    DATE_NEWEST,
    BY_SOURCE;

    fun apply(results: List<SearchResult>): List<SearchResult> = when (this) {
        RELEVANCE -> results
        DATE_NEWEST -> results.sortedWith(
            compareByDescending { dateKey(it.publicationDate) }
        )
        BY_SOURCE -> results.sortedBy { it.source.ordinal }
    }

    companion object {
        /**
         * Converts a publication date string to a sort key.
         * Both "2024-01-15" (arXiv) and "2024 Jan" (PubMed) start with the year,
         * so descending lexicographic order puts newest results first.
         * Empty strings (Materials Project) sort last.
         */
        private fun dateKey(date: String): String =
            date.ifEmpty { "0000" }
    }
}

/** Displays ranked search results from all active sources, with source and date filters. */
class SearchResultsActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_RESULT = "search_result"
    }

    private lateinit var progressBar: ProgressBar
    private lateinit var emptyState: TextView
    private lateinit var resultsCount: TextView
    private lateinit var skeletonContainer: LinearLayout
    private lateinit var recyclerView: RecyclerView
    private lateinit var swipeRefresh: SwipeRefreshLayout
    private lateinit var compareBar: LinearLayout
    private lateinit var selectionCountText: TextView
    private lateinit var btnCompare: MaterialButton
    private lateinit var errorState: LinearLayout
    private lateinit var errorTitle: TextView
    private lateinit var errorMessage: TextView
    private lateinit var btnRetry: MaterialButton
    private lateinit var btnLoadMore: MaterialButton
    private lateinit var chipArxiv: Chip
    private lateinit var chipPubmed: Chip
    private lateinit var chipMaterials: Chip
    private lateinit var relatedSearchesBar: android.widget.HorizontalScrollView
    private lateinit var relatedSearchesChips: ChipGroup

    private val executor = Executors.newSingleThreadExecutor()
    private lateinit var searchManager: SearchManager
    private lateinit var searchCache: SearchCache
    private lateinit var query: String

    private var allResults: List<SearchResult> = emptyList()
    private var currentFilter = SearchFilter()
    private var currentSort = SortOrder.RELEVANCE
    private var selectedIds: Set<String> = emptySet()
    private var currentAdapter: SearchResultsAdapter? = null
    private lateinit var appPreferences: AppPreferences
    private var currentOffset = 0
    private var lastPageHadResults = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_search_results)
        initViews()

        appPreferences = AppPreferences(this)
        val timeoutSec = timeoutSeconds(appPreferences.networkTimeoutPreference)
        val httpClient = OkHttpClient.Builder()
            .connectTimeout(timeoutSec, java.util.concurrent.TimeUnit.SECONDS)
            .readTimeout(timeoutSec, java.util.concurrent.TimeUnit.SECONDS)
            .build()
        searchManager = SearchManager(httpClient, BuildConfig.MATERIALS_PROJECT_API_KEY)
        searchCache = SearchCache(this)

        query = intent.getStringExtra(MainActivity.EXTRA_QUERY) ?: ""
        supportActionBar?.title = query
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        swipeRefresh.setOnRefreshListener {
            allResults = emptyList()
            currentOffset = 0
            errorState.isVisible = false
            runSearch(query, showSkeleton = false)
        }
        btnRetry.setOnClickListener { errorState.isVisible = false; runSearch(query) }
        btnLoadMore.setOnClickListener {
            btnLoadMore.text = getString(R.string.load_more_loading)
            btnLoadMore.isEnabled = false
            runSearch(query, offset = currentOffset + 10, append = true)
        }
        findViewById<MaterialButton>(R.id.btn_clear_selection).setOnClickListener {
            selectedIds = emptySet()
            currentAdapter?.selectedIds = selectedIds
            updateCompareBar()
        }
        btnCompare.setOnClickListener { openCompare() }

        // Pre-apply the user's default source preferences. If a source is disabled in
        // settings, it is excluded from results until the user explicitly re-enables it
        // via the filter chips for this session.
        val enabledSources = AppPreferences(this).enabledSources()
        if (enabledSources.size < 3) {
            currentFilter = SearchFilter(sources = enabledSources)
        }

        setupFilterChips()

        // Show cached results immediately so the user sees something while the live
        // search is in flight. The cache is only used when the query matches exactly.
        val cached = searchCache.load()
        if (cached != null && cached.first == query) {
            allResults = cached.second
            applyFilter()
        }

        runSearch(query)
    }

    private fun initViews() {
        progressBar = findViewById(R.id.progress_bar)
        emptyState = findViewById(R.id.empty_state)
        resultsCount = findViewById(R.id.results_count)
        skeletonContainer = findViewById(R.id.skeleton_container)
        recyclerView = findViewById(R.id.results_recycler)
        swipeRefresh = findViewById(R.id.swipe_refresh)
        compareBar = findViewById(R.id.compare_bar)
        selectionCountText = findViewById(R.id.selection_count_text)
        btnCompare = findViewById(R.id.btn_compare)
        errorState = findViewById(R.id.error_state)
        errorTitle = findViewById(R.id.error_title)
        errorMessage = findViewById(R.id.error_message)
        btnRetry = findViewById(R.id.btn_retry)
        btnLoadMore = findViewById(R.id.btn_load_more)
        chipArxiv = findViewById(R.id.chip_arxiv)
        chipPubmed = findViewById(R.id.chip_pubmed)
        chipMaterials = findViewById(R.id.chip_materials)
        relatedSearchesBar = findViewById(R.id.related_searches_bar)
        relatedSearchesChips = findViewById(R.id.related_searches_chips)
        recyclerView.layoutManager = LinearLayoutManager(this)
    }

    private fun setupFilterChips() {
        val chipDate = findViewById<Chip>(R.id.chip_date)

        val sourceChipMap = mapOf(
            chipArxiv to SearchResult.Source.ARXIV,
            chipPubmed to SearchResult.Source.PUBMED,
            chipMaterials to SearchResult.Source.MATERIALS_PROJECT
        )

        // Reflect the initial filter state (set from preferences before this call)
        sourceChipMap.forEach { (chip, source) ->
            if (currentFilter.sources.isNotEmpty()) {
                chip.isChecked = source in currentFilter.sources
            }
        }

        sourceChipMap.forEach { (chip, source) ->
            chip.setOnCheckedChangeListener { _, _ ->
                val activeSources = sourceChipMap
                    .filter { (c, _) -> c.isChecked }
                    .map { (_, s) -> s }
                    .toSet()
                currentFilter = currentFilter.copy(sources = activeSources)
                applyFilter()
            }
        }

        chipDate.setOnClickListener { showDateRangeDialog() }

        val chipSort = findViewById<Chip>(R.id.chip_sort)
        chipSort.setOnClickListener { showSortDialog(chipSort) }
    }

    private fun showSortDialog(chipSort: Chip) {
        val options = arrayOf(
            getString(R.string.sort_relevance),
            getString(R.string.sort_date_newest),
            getString(R.string.sort_by_source)
        )
        val currentIndex = currentSort.ordinal

        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.sort_label)
            .setSingleChoiceItems(options, currentIndex) { dialog, which ->
                currentSort = SortOrder.entries[which]
                chipSort.text = options[which]
                applyFilter()
                dialog.dismiss()
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun showDateRangeDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_date_filter, null)
        val fromInput = dialogView.findViewById<TextInputEditText>(R.id.year_from_input)
        val toInput = dialogView.findViewById<TextInputEditText>(R.id.year_to_input)

        currentFilter.yearFrom?.let { fromInput.setText(it.toString()) }
        currentFilter.yearTo?.let { toInput.setText(it.toString()) }

        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.filter_by_year)
            .setView(dialogView)
            .setPositiveButton(R.string.filter_apply) { _, _ ->
                val yearFrom = fromInput.text?.toString()?.trim()?.toIntOrNull()
                val yearTo = toInput.text?.toString()?.trim()?.toIntOrNull()
                currentFilter = currentFilter.copy(yearFrom = yearFrom, yearTo = yearTo)
                updateDateChip()
                applyFilter()
            }
            .setNeutralButton(R.string.filter_clear) { _, _ ->
                currentFilter = currentFilter.copy(yearFrom = null, yearTo = null)
                updateDateChip()
                applyFilter()
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun updateDateChip() {
        val chip = findViewById<Chip>(R.id.chip_date)
        val yearFrom = currentFilter.yearFrom
        val yearTo = currentFilter.yearTo
        chip.text = when {
            yearFrom != null && yearTo != null -> "$yearFrom–$yearTo"
            yearFrom != null -> "From $yearFrom"
            yearTo != null -> "Until $yearTo"
            else -> getString(R.string.filter_any_date)
        }
        chip.isChecked = yearFrom != null || yearTo != null
    }

    private fun applyFilter() {
        val filtered = currentSort.apply(currentFilter.apply(allResults))
        if (filtered.isEmpty() && allResults.isNotEmpty()) {
            resultsCount.isVisible = false
            emptyState.text = getString(R.string.results_empty_filtered)
            emptyState.isVisible = true
            recyclerView.isVisible = false
        } else if (filtered.isEmpty()) {
            resultsCount.isVisible = false
            emptyState.text = getString(R.string.results_empty)
            emptyState.isVisible = true
            recyclerView.isVisible = false
        } else {
            resultsCount.text = if (filtered.size < allResults.size) {
                getString(R.string.results_count_filtered, filtered.size, allResults.size)
            } else {
                getString(R.string.results_count, filtered.size)
            }
            resultsCount.isVisible = true
            emptyState.isVisible = false
            recyclerView.isVisible = true
            val saveCounts = filtered.associate { it.id to appPreferences.getSaveCount(it.id) }
            val adapter = SearchResultsAdapter(
                filtered, ::openDetail, ::onLongPress, ::shareResult, query,
                popularIds(saveCounts), appPreferences.fontSizePreference
            )
            adapter.selectedIds = selectedIds
            currentAdapter = adapter
            recyclerView.adapter = adapter
        }
        chipArxiv.text = sourceChipLabel(SearchResult.Source.ARXIV, allResults)
        chipPubmed.text = sourceChipLabel(SearchResult.Source.PUBMED, allResults)
        chipMaterials.text = sourceChipLabel(SearchResult.Source.MATERIALS_PROJECT, allResults)

        val suggestions = relatedSearches(query, allResults)
        relatedSearchesChips.removeAllViews()
        relatedSearchesBar.isVisible = suggestions.isNotEmpty()
        for (suggestion in suggestions) {
            val chip = Chip(this).apply {
                text = suggestion
                isClickable = true
                isFocusable = true
            }
            chip.setOnClickListener {
                startActivity(
                    Intent(this, SearchResultsActivity::class.java)
                        .putExtra(MainActivity.EXTRA_QUERY, suggestion)
                )
            }
            relatedSearchesChips.addView(chip)
        }
    }

    private fun onLongPress(result: SearchResult) {
        val sheet = ResultPreviewBottomSheet.newInstance(result)
        sheet.onOpenDetails = { openDetail(result) }
        sheet.show(supportFragmentManager, "result_preview")
    }

    private fun shareResult(result: SearchResult) {
        val payload = buildSharePayload(result)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, payload.subject)
            putExtra(Intent.EXTRA_TEXT, payload.text)
        }
        startActivity(Intent.createChooser(shareIntent, payload.subject))
    }

    private fun updateCompareBar() {
        val count = selectedIds.size
        if (count == 0) {
            compareBar.visibility = View.GONE
        } else {
            compareBar.visibility = View.VISIBLE
            selectionCountText.text = getString(R.string.compare_selected, count)
            btnCompare.isEnabled = count >= 2
        }
    }

    private fun openCompare() {
        val selected = allResults.filter { it.id in selectedIds }
        val intent = Intent(this, CompareActivity::class.java)
            .putExtra(CompareActivity.EXTRA_RESULTS_JSON, Gson().toJson(selected))
        startActivity(intent)
    }

    private fun runSearch(query: String, showSkeleton: Boolean = true, offset: Int = 0, append: Boolean = false) {
        if (!isOnline()) {
            showErrorState(
                getString(R.string.error_offline_title),
                getString(R.string.error_offline_message)
            )
            swipeRefresh.isRefreshing = false
            return
        }
        if (!append) showLoading(showSkeleton)
        executor.execute {
            val searchResults = searchManager.search(query, offset)
            runOnUiThread {
                if (!append) {
                    skeletonContainer.clearAnimation()
                    skeletonContainer.isVisible = false
                    progressBar.isVisible = false
                    swipeRefresh.isRefreshing = false
                    swipeRefresh.isVisible = true
                }
                if (append) {
                    currentOffset = offset
                    allResults = allResults + searchResults.results
                    lastPageHadResults = searchResults.results.isNotEmpty()
                } else {
                    currentOffset = 0
                    allResults = searchResults.results
                    lastPageHadResults = searchResults.results.isNotEmpty()
                    appPreferences.recordSearch()
                    appPreferences.recordSearchQuery(query)
                    if (searchResults.results.isNotEmpty()) {
                        searchCache.save(query, searchResults.results)
                    }
                }
                if (allResults.isEmpty() && searchResults.hasErrors()) {
                    showErrorState(
                        getString(R.string.error_all_failed_title),
                        getString(R.string.error_all_failed_message)
                    )
                } else {
                    applyFilter()
                    if (searchResults.hasErrors()) {
                        val failedSources = searchResults.errors.map { raw ->
                            SOURCE_DISPLAY_NAMES.entries.firstOrNull { raw.startsWith(it.key) }?.value ?: "A source"
                        }
                        val msg = getString(R.string.error_partial_snack, failedSources.joinToString(", "))
                        Snackbar.make(recyclerView, msg, Snackbar.LENGTH_LONG)
                            .setAction(R.string.error_retry) { runSearch(query, showSkeleton = false) }
                            .show()
                    }
                }
                btnLoadMore.text = getString(R.string.load_more)
                btnLoadMore.isEnabled = true
                btnLoadMore.isVisible = allResults.isNotEmpty() && lastPageHadResults
            }
        }
    }

    private fun showErrorState(title: String, message: String) {
        errorTitle.text = title
        errorMessage.text = message
        errorState.isVisible = true
        emptyState.isVisible = false
        resultsCount.isVisible = false
        swipeRefresh.isVisible = false
        skeletonContainer.clearAnimation()
        skeletonContainer.isVisible = false
    }

    private fun isOnline(): Boolean {
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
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

    private fun showLoading(showSkeleton: Boolean) {
        progressBar.isVisible = false
        emptyState.isVisible = false
        errorState.isVisible = false
        resultsCount.isVisible = false
        if (showSkeleton) {
            skeletonContainer.startAnimation(
                AnimationUtils.loadAnimation(this, R.anim.skeleton_pulse)
            )
            skeletonContainer.isVisible = true
            swipeRefresh.isVisible = false
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_search_results, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId != R.id.action_top_keywords) return super.onOptionsItemSelected(item)
        val keywords = topKeywords(allResults)
        val message = if (keywords.isEmpty()) getString(R.string.top_keywords_empty)
            else keywords.mapIndexed { i, kw -> "${i + 1}. ${kw.word}  (${kw.count})" }.joinToString("\n")
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.top_keywords_title)
            .setMessage(message)
            .setPositiveButton(android.R.string.ok, null)
            .show()
        return true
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
