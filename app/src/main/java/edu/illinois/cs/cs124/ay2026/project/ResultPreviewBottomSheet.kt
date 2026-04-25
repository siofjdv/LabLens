package edu.illinois.cs.cs124.ay2026.project

import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.button.MaterialButton
import edu.illinois.cs.cs124.ay2026.project.model.SearchResult

/** Bottom sheet showing a quick preview of a search result without opening DetailActivity. */
class ResultPreviewBottomSheet : BottomSheetDialogFragment() {

    companion object {
        private const val ARG_ID = "id"
        private const val ARG_TITLE = "title"
        private const val ARG_AUTHORS = "authors"
        private const val ARG_ABSTRACT = "abstract"
        private const val ARG_DATE = "date"
        private const val ARG_SOURCE_LABEL = "source_label"
        private const val ARG_SOURCE_ORDINAL = "source_ordinal"
        private const val ARG_URL = "url"

        fun newInstance(result: SearchResult): ResultPreviewBottomSheet {
            val args = bundleOf(
                ARG_ID to result.id,
                ARG_TITLE to result.title,
                ARG_AUTHORS to result.authors,
                ARG_ABSTRACT to result.abstractText,
                ARG_DATE to result.publicationDate,
                ARG_SOURCE_LABEL to result.sourceLabel,
                ARG_SOURCE_ORDINAL to result.source.ordinal,
                ARG_URL to result.url
            )
            return ResultPreviewBottomSheet().apply { arguments = args }
        }
    }

    var onOpenDetails: (() -> Unit)? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.bottom_sheet_result_preview, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val args = requireArguments()
        val sourceLabel = args.getString(ARG_SOURCE_LABEL, "")
        val sourceOrdinal = args.getInt(ARG_SOURCE_ORDINAL)
        val source = SearchResult.Source.entries[sourceOrdinal]
        val abstractText = args.getString(ARG_ABSTRACT, "")

        val preview = buildPreview(
            SearchResult(
                args.getString(ARG_ID, ""),
                args.getString(ARG_TITLE, ""),
                args.getString(ARG_AUTHORS, ""),
                abstractText,
                args.getString(ARG_DATE, ""),
                args.getString(ARG_URL, ""),
                source
            )
        )

        val sourceBadge = view.findViewById<TextView>(R.id.preview_source_badge)
        sourceBadge.text = sourceLabel
        (sourceBadge.background.mutate() as GradientDrawable).setColor(
            ContextCompat.getColor(requireContext(), badgeColorRes(source))
        )

        view.findViewById<TextView>(R.id.preview_date).apply {
            text = preview.date
            isVisible = preview.date.isNotEmpty()
        }
        view.findViewById<TextView>(R.id.preview_reading_time).apply {
            text = preview.readingTime
            isVisible = preview.readingTime.isNotEmpty()
        }
        view.findViewById<TextView>(R.id.preview_title).text = preview.title
        view.findViewById<TextView>(R.id.preview_authors).apply {
            text = preview.authors
            isVisible = preview.authors.isNotEmpty()
        }
        view.findViewById<TextView>(R.id.preview_abstract).apply {
            text = preview.abstractSummary
            isVisible = preview.abstractSummary.isNotEmpty()
        }

        view.findViewById<MaterialButton>(R.id.preview_btn_open).setOnClickListener {
            dismiss()
            onOpenDetails?.invoke()
        }
    }

    private fun badgeColorRes(source: SearchResult.Source) = when (source) {
        SearchResult.Source.ARXIV -> R.color.source_arxiv
        SearchResult.Source.PUBMED -> R.color.source_pubmed
        SearchResult.Source.MATERIALS_PROJECT -> R.color.source_materials
    }
}
