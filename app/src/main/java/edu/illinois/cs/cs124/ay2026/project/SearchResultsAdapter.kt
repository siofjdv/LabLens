package edu.illinois.cs.cs124.ay2026.project

import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView
import edu.illinois.cs.cs124.ay2026.project.model.SearchResult

/** Displays a list of SearchResult objects. Supports long-press selection for comparison. */
class SearchResultsAdapter(
    private val results: List<SearchResult>,
    private val onResultClick: (SearchResult) -> Unit,
    private val onResultLongClick: (SearchResult) -> Unit = {},
    private val onShareClick: (SearchResult) -> Unit = {},
    var query: String = "",
    var popularIds: Set<String> = emptySet(),
    var fontSizePreference: FontSizePreference = FontSizePreference.MEDIUM
) : RecyclerView.Adapter<SearchResultsAdapter.ViewHolder>() {

    var selectedIds: Set<String> = emptySet()
        set(value) {
            field = value
            notifyDataSetChanged()
        }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_search_result, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) =
        holder.bind(results[position], selectedIds, popularIds, query,
            fontSizePreference, onResultClick, onResultLongClick, onShareClick)

    override fun getItemCount() = results.size

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val card = itemView as MaterialCardView
        private val sourceBadge: TextView = itemView.findViewById(R.id.source_badge)
        private val popularBadge: TextView = itemView.findViewById(R.id.popular_badge)
        private val freshnessBadge: TextView = itemView.findViewById(R.id.freshness_badge)
        private val date: TextView = itemView.findViewById(R.id.result_date)
        private val title: TextView = itemView.findViewById(R.id.result_title)
        private val authors: TextView = itemView.findViewById(R.id.result_authors)
        private val abstractSnippet: TextView = itemView.findViewById(R.id.result_abstract)
        private val shareButton: View = itemView.findViewById(R.id.result_share_button)

        fun bind(
            result: SearchResult,
            selectedIds: Set<String>,
            popularIds: Set<String>,
            query: String,
            fontSizePreference: FontSizePreference,
            onClick: (SearchResult) -> Unit,
            onLongClick: (SearchResult) -> Unit,
            onShare: (SearchResult) -> Unit
        ) {
            val context = itemView.context

            title.textSize = listTitleTextSizeSp(fontSizePreference)
            abstractSnippet.textSize = listAbstractTextSizeSp(fontSizePreference)

            sourceBadge.text = result.sourceLabel
            (sourceBadge.background.mutate() as GradientDrawable).setColor(
                ContextCompat.getColor(context, badgeColorRes(result.source))
            )

            if (result.id in popularIds) {
                (popularBadge.background.mutate() as GradientDrawable).setColor(
                    ContextCompat.getColor(context, R.color.popular_badge)
                )
                popularBadge.isVisible = true
            } else {
                popularBadge.isVisible = false
            }

            val freshness = freshnessLevel(result.publicationDate)
            val label = freshnessLabel(freshness)
            if (label != null) {
                freshnessBadge.text = label
                val colorRes = if (freshness == FreshnessLevel.NEW) R.color.freshness_new
                               else R.color.freshness_recent
                (freshnessBadge.background.mutate() as GradientDrawable).setColor(
                    ContextCompat.getColor(context, colorRes)
                )
                freshnessBadge.isVisible = true
            } else {
                freshnessBadge.isVisible = false
            }

            date.text = result.publicationDate
            title.text = highlightQuery(result.title, query)

            authors.text = result.authors
            authors.isVisible = result.authors.isNotEmpty()

            abstractSnippet.text = result.abstractText
            abstractSnippet.isVisible = result.abstractText.isNotEmpty()

            val selected = result.id in selectedIds
            card.strokeWidth = if (selected) dpToPx(context, 2) else 0
            card.strokeColor = ContextCompat.getColor(context, R.color.blue_700)

            // Build a combined content description so TalkBack reads the card as one unit
            card.contentDescription = buildString {
                append(result.title)
                append(". ")
                append(result.sourceLabel)
                if (result.publicationDate.isNotEmpty()) {
                    append(", ")
                    append(result.publicationDate)
                }
                if (result.authors.isNotEmpty()) {
                    append(". ")
                    append(result.authors)
                }
                if (selected) {
                    append(". ")
                    append(context.getString(R.string.cd_result_selected))
                }
            }

            shareButton.isVisible = result.url.isNotEmpty()
            shareButton.setOnClickListener { onShare(result) }

            itemView.setOnClickListener { onClick(result) }
            itemView.setOnLongClickListener { onLongClick(result); true }
        }

        private fun badgeColorRes(source: SearchResult.Source) = when (source) {
            SearchResult.Source.ARXIV -> R.color.source_arxiv
            SearchResult.Source.PUBMED -> R.color.source_pubmed
            SearchResult.Source.MATERIALS_PROJECT -> R.color.source_materials
        }

        private fun dpToPx(context: android.content.Context, dp: Int) =
            (dp * context.resources.displayMetrics.density).toInt()
    }
}
