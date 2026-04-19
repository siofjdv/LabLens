package edu.illinois.cs.cs124.ay2026.project

import android.os.Bundle
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.google.android.material.button.MaterialButtonToggleGroup
import com.google.android.material.progressindicator.LinearProgressIndicator
import com.google.android.material.switchmaterial.SwitchMaterial
import edu.illinois.cs.cs124.ay2026.project.db.AppDatabase
import java.util.concurrent.Executors

/** Lets the user choose which sources are included in searches by default. */
class SettingsActivity : AppCompatActivity() {

    private val executor = Executors.newSingleThreadExecutor()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        supportActionBar?.let {
            it.title = getString(R.string.settings_title)
            it.setDisplayHomeAsUpEnabled(true)
        }

        val prefs = AppPreferences(this)

        val switchArxiv = findViewById<SwitchMaterial>(R.id.switch_arxiv)
        val switchPubmed = findViewById<SwitchMaterial>(R.id.switch_pubmed)
        val switchMaterials = findViewById<SwitchMaterial>(R.id.switch_materials)

        switchArxiv.isChecked = prefs.arxivEnabled
        switchPubmed.isChecked = prefs.pubmedEnabled
        switchMaterials.isChecked = prefs.materialsEnabled

        // Tapping anywhere on the row toggles the switch
        findViewById<android.view.View>(R.id.row_arxiv).setOnClickListener {
            switchArxiv.toggle()
        }
        findViewById<android.view.View>(R.id.row_pubmed).setOnClickListener {
            switchPubmed.toggle()
        }
        findViewById<android.view.View>(R.id.row_materials).setOnClickListener {
            switchMaterials.toggle()
        }

        switchArxiv.setOnCheckedChangeListener { _, checked -> prefs.arxivEnabled = checked }
        switchPubmed.setOnCheckedChangeListener { _, checked -> prefs.pubmedEnabled = checked }
        switchMaterials.setOnCheckedChangeListener { _, checked -> prefs.materialsEnabled = checked }

        val switchHaptic = findViewById<SwitchMaterial>(R.id.switch_haptic)
        switchHaptic.isChecked = prefs.hapticFeedbackEnabled
        findViewById<android.view.View>(R.id.row_haptic).setOnClickListener { switchHaptic.toggle() }
        switchHaptic.setOnCheckedChangeListener { _, checked -> prefs.hapticFeedbackEnabled = checked }

        val timeoutToggle = findViewById<MaterialButtonToggleGroup>(R.id.timeout_toggle)
        timeoutToggle.check(when (prefs.networkTimeoutPreference) {
            NetworkTimeoutPreference.FIVE   -> R.id.timeout_5s
            NetworkTimeoutPreference.TEN    -> R.id.timeout_10s
            NetworkTimeoutPreference.THIRTY -> R.id.timeout_30s
        })
        timeoutToggle.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                prefs.networkTimeoutPreference = when (checkedId) {
                    R.id.timeout_5s  -> NetworkTimeoutPreference.FIVE
                    R.id.timeout_30s -> NetworkTimeoutPreference.THIRTY
                    else             -> NetworkTimeoutPreference.TEN
                }
            }
        }

        val fontToggle = findViewById<MaterialButtonToggleGroup>(R.id.font_size_toggle)
        fontToggle.check(when (prefs.fontSizePreference) {
            FontSizePreference.SMALL  -> R.id.font_size_small
            FontSizePreference.MEDIUM -> R.id.font_size_medium
            FontSizePreference.LARGE  -> R.id.font_size_large
        })
        fontToggle.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                prefs.fontSizePreference = when (checkedId) {
                    R.id.font_size_small -> FontSizePreference.SMALL
                    R.id.font_size_large -> FontSizePreference.LARGE
                    else                 -> FontSizePreference.MEDIUM
                }
            }
        }

        findViewById<TextView>(R.id.daily_search_message).text =
            dailySearchMessage(prefs.todaySearchCount)

        loadStats(prefs)
        bindFrequentSearches(prefs.topSearchTerms())
    }

    private fun loadStats(prefs: AppPreferences) {
        val dao = AppDatabase.getInstance(this).savedItemDao()
        executor.execute {
            val items = dao.getAll()
            val stats = computeSearchStats(items, prefs.totalSearchCount)
            runOnUiThread { bindStats(stats) }
        }
    }

    private fun bindStats(stats: SearchStats) {
        findViewById<TextView>(R.id.stat_total_searches).text = stats.totalSearches.toString()
        findViewById<TextView>(R.id.stat_total_saved).text = stats.totalSaved.toString()
        findViewById<TextView>(R.id.stat_top_source).text =
            stats.mostUsedSource ?: getString(R.string.stats_none)
    }

    private fun bindFrequentSearches(terms: List<SearchTermFrequency>) {
        val container = findViewById<LinearLayout>(R.id.analytics_chart_container)
        val emptyView = findViewById<TextView>(R.id.analytics_empty)
        if (terms.isEmpty()) {
            emptyView.isVisible = true
            return
        }
        val maxCount = terms.first().count
        val rowHeight = resources.getDimensionPixelSize(R.dimen.analytics_row_height)
        for (term in terms) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = android.view.Gravity.CENTER_VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, rowHeight
                ).also { it.bottomMargin = resources.getDimensionPixelSize(R.dimen.analytics_row_gap) }
            }
            val label = TextView(this).apply {
                text = term.query
                textSize = 13f
                maxLines = 1
                ellipsize = android.text.TextUtils.TruncateAt.END
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 2f)
            }
            val bar = LinearProgressIndicator(this).apply {
                max = maxCount
                progress = term.count
                isIndeterminate = false
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 3f)
            }
            val countLabel = TextView(this).apply {
                text = term.count.toString()
                textSize = 12f
                textAlignment = android.view.View.TEXT_ALIGNMENT_TEXT_END
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
                ).also { it.marginStart = resources.getDimensionPixelSize(R.dimen.analytics_count_margin) }
            }
            row.addView(label)
            row.addView(bar)
            row.addView(countLabel)
            container.addView(row)
        }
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
