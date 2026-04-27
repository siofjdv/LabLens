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
import edu.illinois.cs.cs124.ay2026.project.db.SavedItem

/** Displays a list of SavedItems. Supports long-press selection for batch delete and pin toggle. */
class SavedItemsAdapter(
    private val items: List<SavedItem>,
    private val onItemClick: (SavedItem) -> Unit,
    private val onItemLongClick: (SavedItem) -> Unit = {},
    private val onPinToggle: (SavedItem) -> Unit = {}
) : RecyclerView.Adapter<SavedItemsAdapter.ViewHolder>() {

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
        holder.bind(items[position], selectedIds, onItemClick, onItemLongClick, onPinToggle)

    override fun getItemCount() = items.size

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val card = itemView as MaterialCardView
        private val sourceBadge: TextView = itemView.findViewById(R.id.source_badge)
        private val pinBadge: TextView = itemView.findViewById(R.id.pin_badge)
        private val date: TextView = itemView.findViewById(R.id.result_date)
        private val title: TextView = itemView.findViewById(R.id.result_title)
        private val authors: TextView = itemView.findViewById(R.id.result_authors)
        private val abstractSnippet: TextView = itemView.findViewById(R.id.result_abstract)
        private val ratingText: TextView = itemView.findViewById(R.id.result_rating)

        fun bind(
            item: SavedItem,
            selectedIds: Set<String>,
            onClick: (SavedItem) -> Unit,
            onLongClick: (SavedItem) -> Unit,
            onPinToggle: (SavedItem) -> Unit
        ) {
            val context = itemView.context

            sourceBadge.text = item.source
            (sourceBadge.background.mutate() as GradientDrawable).setColor(
                ContextCompat.getColor(context, badgeColorRes(item.source))
            )

            pinBadge.isVisible = item.pinned
            if (item.pinned) {
                (pinBadge.background.mutate() as GradientDrawable).setColor(
                    ContextCompat.getColor(context, R.color.pin_badge)
                )
            }
            pinBadge.setOnClickListener { onPinToggle(item) }

            date.text = item.publicationDate
            title.text = item.title

            authors.text = item.authors
            authors.isVisible = item.authors.isNotEmpty()

            abstractSnippet.text = item.abstractText
            abstractSnippet.isVisible = item.abstractText.isNotEmpty()

            val stars = ratingToStars(item.rating)
            ratingText.text = stars
            ratingText.isVisible = stars.isNotEmpty()

            val selected = item.id in selectedIds
            val labelColor = colorLabelArgb(ColorLabel.fromName(item.colorLabel))
            card.strokeWidth = dpToPx(context, if (selected || labelColor != null) 2 else 1)
            card.strokeColor = when {
                selected     -> ContextCompat.getColor(context, R.color.blue_700)
                labelColor != null -> labelColor
                else         -> ContextCompat.getColor(context, R.color.card_stroke)
            }

            card.contentDescription = buildString {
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
                if (item.pinned) {
                    append(". ")
                    append(context.getString(R.string.pin_badge))
                }
                val cl = ColorLabel.fromName(item.colorLabel)
                if (cl != ColorLabel.NONE) {
                    append(". ")
                    append(cl.name.lowercase().replaceFirstChar { it.uppercase() })
                    append(" label")
                }
                if (selected) {
                    append(". ")
                    append(context.getString(R.string.cd_result_selected))
                }
            }

            itemView.setOnClickListener { onClick(item) }
            itemView.setOnLongClickListener { onLongClick(item); true }
        }

        private fun badgeColorRes(source: String) = when (source) {
            "arXiv" -> R.color.source_arxiv
            "PubMed" -> R.color.source_pubmed
            "Materials Project" -> R.color.source_materials
            else -> R.color.blue_700
        }

        private fun dpToPx(context: android.content.Context, dp: Int) =
            (dp * context.resources.displayMetrics.density).toInt()
    }
}
