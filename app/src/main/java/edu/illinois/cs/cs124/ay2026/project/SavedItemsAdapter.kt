package edu.illinois.cs.cs124.ay2026.project

import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import edu.illinois.cs.cs124.ay2026.project.db.SavedItem

/** Displays a list of SavedItems in the saved items RecyclerView. */
class SavedItemsAdapter(
    private val items: List<SavedItem>,
    private val onItemClick: (SavedItem) -> Unit
) : RecyclerView.Adapter<SavedItemsAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_search_result, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) =
        holder.bind(items[position], onItemClick)

    override fun getItemCount() = items.size

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val sourceBadge: TextView = itemView.findViewById(R.id.source_badge)
        private val date: TextView = itemView.findViewById(R.id.result_date)
        private val title: TextView = itemView.findViewById(R.id.result_title)
        private val authors: TextView = itemView.findViewById(R.id.result_authors)
        private val abstractSnippet: TextView = itemView.findViewById(R.id.result_abstract)

        fun bind(item: SavedItem, onClick: (SavedItem) -> Unit) {
            val context = itemView.context

            sourceBadge.text = item.source
            (sourceBadge.background.mutate() as GradientDrawable).setColor(
                ContextCompat.getColor(context, badgeColorRes(item.source))
            )

            date.text = item.publicationDate
            title.text = item.title

            authors.text = item.authors
            authors.isVisible = item.authors.isNotEmpty()

            abstractSnippet.text = item.abstractText
            abstractSnippet.isVisible = item.abstractText.isNotEmpty()

            // Build a combined content description so TalkBack reads the card as one unit
            itemView.contentDescription = buildString {
                append(item.title)
                append(". ")
                append(item.source)
                if (item.publicationDate.isNotEmpty()) {
                    append(", ")
                    append(item.publicationDate)
                }
                if (item.authors.isNotEmpty()) {
                    append(". ")
                    append(item.authors)
                }
            }

            itemView.setOnClickListener { onClick(item) }
        }

        private fun badgeColorRes(source: String) = when (source) {
            "arXiv" -> R.color.source_arxiv
            "PubMed" -> R.color.source_pubmed
            "Materials Project" -> R.color.source_materials
            else -> R.color.blue_700
        }
    }
}
