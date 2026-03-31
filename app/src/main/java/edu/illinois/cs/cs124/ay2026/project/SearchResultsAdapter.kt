package edu.illinois.cs.cs124.ay2026.project

import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import edu.illinois.cs.cs124.ay2026.project.model.SearchResult

/** Displays a list of SearchResult objects in the results RecyclerView. */
class SearchResultsAdapter(
    private val results: List<SearchResult>,
    private val onResultClick: (SearchResult) -> Unit
) : RecyclerView.Adapter<SearchResultsAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_search_result, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) =
        holder.bind(results[position], onResultClick)

    override fun getItemCount() = results.size

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val sourceBadge: TextView = itemView.findViewById(R.id.source_badge)
        private val date: TextView = itemView.findViewById(R.id.result_date)
        private val title: TextView = itemView.findViewById(R.id.result_title)
        private val authors: TextView = itemView.findViewById(R.id.result_authors)
        private val abstractSnippet: TextView = itemView.findViewById(R.id.result_abstract)

        fun bind(result: SearchResult, onClick: (SearchResult) -> Unit) {
            val context = itemView.context

            sourceBadge.text = result.sourceLabel
            (sourceBadge.background.mutate() as GradientDrawable).setColor(
                ContextCompat.getColor(context, badgeColorRes(result.source))
            )

            date.text = result.publicationDate
            title.text = result.title

            authors.text = result.authors
            authors.isVisible = result.authors.isNotEmpty()

            abstractSnippet.text = result.abstractText
            abstractSnippet.isVisible = result.abstractText.isNotEmpty()

            itemView.setOnClickListener { onClick(result) }
        }

        private fun badgeColorRes(source: SearchResult.Source) = when (source) {
            SearchResult.Source.ARXIV -> R.color.source_arxiv
            SearchResult.Source.PUBMED -> R.color.source_pubmed
            SearchResult.Source.MATERIALS_PROJECT -> R.color.source_materials
        }
    }
}
