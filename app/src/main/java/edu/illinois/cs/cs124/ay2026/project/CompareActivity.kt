package edu.illinois.cs.cs124.ay2026.project

import android.graphics.Typeface
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.widget.TableLayout
import android.widget.TableRow
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import edu.illinois.cs.cs124.ay2026.project.model.SearchResult

/** Displays a side-by-side comparison table for two or more selected results. */
class CompareActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_RESULTS_JSON = "results_json"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_compare)

        val json = intent.getStringExtra(EXTRA_RESULTS_JSON) ?: run { finish(); return }
        val type = object : TypeToken<List<SearchResult>>() {}.type
        val results: List<SearchResult> = Gson().fromJson(json, type)

        supportActionBar?.let {
            it.title = getString(R.string.compare_title, results.size)
            it.setDisplayHomeAsUpEnabled(true)
        }

        buildTable(results)
    }

    private fun buildTable(results: List<SearchResult>) {
        val table = findViewById<TableLayout>(R.id.compare_table)
        val colWidthPx = (220 * resources.displayMetrics.density).toInt()

        // Header row: source badge label + truncated title per result
        addRow(
            table,
            label = "",
            values = results.map { it.sourceLabel },
            isHeader = true,
            valueColors = results.map { badgeColor(it.source) },
            colWidthPx = colWidthPx
        )

        // Similarity row — only shown when exactly two results are compared
        if (results.size == 2) {
            val score = similarityScore(results[0], results[1])
            val label = similarityLabel(score)
            addRow(
                table,
                label = getString(R.string.compare_similarity_label),
                values = listOf(getString(R.string.compare_similarity_value, score, label)),
                isHeader = false,
                valueColors = null,
                shaded = false,
                colWidthPx = colWidthPx * results.size
            )
        }

        // Data rows
        val fields = listOf(
            getString(R.string.compare_field_title) to results.map { it.title },
            getString(R.string.compare_field_source) to results.map { it.sourceLabel },
            getString(R.string.compare_field_date) to results.map {
                it.publicationDate.ifEmpty { getString(R.string.compare_none) }
            },
            getString(R.string.compare_field_authors) to results.map {
                it.authors.ifEmpty { getString(R.string.compare_none) }
            },
            getString(R.string.compare_field_abstract) to results.map {
                it.abstractText.ifEmpty { getString(R.string.compare_none) }
            }
        )
        fields.forEachIndexed { index, (label, values) ->
            addRow(table, label, values, isHeader = false, valueColors = null,
                shaded = index % 2 == 0, colWidthPx = colWidthPx)
        }
    }

    private fun addRow(
        table: TableLayout,
        label: String,
        values: List<String>,
        isHeader: Boolean,
        valueColors: List<Int>?,
        shaded: Boolean = false,
        colWidthPx: Int
    ) {
        val row = TableRow(this)
        val rowBg = if (shaded)
            ContextCompat.getColor(this, R.color.compare_row_shaded)
        else
            ContextCompat.getColor(this, R.color.compare_row_normal)
        row.setBackgroundColor(rowBg)

        // Label cell
        val labelCell = TextView(this).apply {
            text = label
            textSize = if (isHeader) 12f else 13f
            setTypeface(null, Typeface.BOLD)
            setTextColor(resolveThemeColor(android.R.attr.textColorSecondary))
            setPadding(dpToPx(16), dpToPx(12), dpToPx(16), dpToPx(12))
            gravity = Gravity.TOP
            layoutParams = TableRow.LayoutParams(dpToPx(80), TableRow.LayoutParams.WRAP_CONTENT)
        }
        row.addView(labelCell)

        // Value cells
        values.forEachIndexed { i, value ->
            val cell = TextView(this).apply {
                text = value
                textSize = if (isHeader) 13f else 14f
                if (isHeader) setTypeface(null, Typeface.BOLD)
                val textColor = valueColors?.getOrNull(i)
                    ?: resolveThemeColor(android.R.attr.textColorPrimary)
                setTextColor(textColor)
                setPadding(dpToPx(12), dpToPx(12), dpToPx(12), dpToPx(12))
                gravity = Gravity.TOP
                layoutParams = TableRow.LayoutParams(colWidthPx, TableRow.LayoutParams.WRAP_CONTENT)
                // Give data cells a "Field: Value" description so TalkBack provides context
                contentDescription = if (label.isNotEmpty()) "$label: $value" else value
            }
            row.addView(cell)
        }

        table.addView(row)

        // Divider
        val divider = android.view.View(this).apply {
            setBackgroundColor(ContextCompat.getColor(this@CompareActivity, R.color.compare_divider))
            layoutParams = TableLayout.LayoutParams(
                TableLayout.LayoutParams.MATCH_PARENT, 1)
        }
        table.addView(divider)
    }

    /** Resolves a theme attribute (e.g. android.R.attr.textColorPrimary) to its colour value. */
    private fun resolveThemeColor(attr: Int): Int {
        val tv = TypedValue()
        theme.resolveAttribute(attr, tv, true)
        return tv.data
    }

    private fun badgeColor(source: SearchResult.Source) = ContextCompat.getColor(
        this, when (source) {
            SearchResult.Source.ARXIV -> R.color.source_arxiv
            SearchResult.Source.PUBMED -> R.color.source_pubmed
            SearchResult.Source.MATERIALS_PROJECT -> R.color.source_materials
        }
    )

    private fun dpToPx(dp: Int) = (dp * resources.displayMetrics.density).toInt()

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
