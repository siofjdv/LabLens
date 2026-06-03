package edu.illinois.cs.cs124.ay2026.project

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.textfield.TextInputEditText
import edu.illinois.cs.cs124.ay2026.project.db.AppDatabase
import edu.illinois.cs.cs124.ay2026.project.db.SavedItem
import java.util.concurrent.Executors

/** Full metadata view for a single search result, with save/unsave support. */
class DetailActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID = "result_id"
        const val EXTRA_TITLE = "title"
        const val EXTRA_AUTHORS = "authors"
        const val EXTRA_ABSTRACT = "abstract"
        const val EXTRA_DATE = "date"
        const val EXTRA_SOURCE = "source"
        const val EXTRA_URL = "url"
    }

    private val executor = Executors.newSingleThreadExecutor()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)

        val id = intent.getStringExtra(EXTRA_ID) ?: ""
        val title = intent.getStringExtra(EXTRA_TITLE) ?: ""
        val authors = intent.getStringExtra(EXTRA_AUTHORS) ?: ""
        val abstractText = intent.getStringExtra(EXTRA_ABSTRACT) ?: ""
        val date = intent.getStringExtra(EXTRA_DATE) ?: ""
        val source = intent.getStringExtra(EXTRA_SOURCE) ?: ""
        val url = intent.getStringExtra(EXTRA_URL) ?: ""

        supportActionBar?.let {
            it.title = source
            it.setDisplayHomeAsUpEnabled(true)
        }

        val appPrefs = AppPreferences(this)
        appPrefs.recordRecentlyViewed(
            RecentlyViewedItem(id, title, authors, abstractText, date, source, url)
        )

        val openCount = appPrefs.incrementOpenCount(id)
        val viewCountView = findViewById<TextView>(R.id.detail_view_count)
        val viewCountLabel = formatOpenCount(openCount)
        if (viewCountLabel != null) {
            viewCountView.text = viewCountLabel
            viewCountView.isVisible = true
        }

        val sourceBadge = findViewById<TextView>(R.id.detail_source_badge)
        sourceBadge.text = source
        (sourceBadge.background.mutate() as GradientDrawable)
            .setColor(badgeColorForSource(source))

        val titleView = findViewById<TextView>(R.id.detail_title)
        titleView.textSize = detailTitleTextSizeSp(appPrefs.fontSizePreference)
        titleView.text = title

        val authorsView = findViewById<TextView>(R.id.detail_authors)
        authorsView.text = authors
        authorsView.isVisible = authors.isNotEmpty()

        val dateView = findViewById<TextView>(R.id.detail_date)
        dateView.text = date
        dateView.isVisible = date.isNotEmpty()

        val readingTimeView = findViewById<TextView>(R.id.detail_reading_time)
        val readingTimeLabel = estimateReadingTime(abstractText)
        readingTimeView.text = readingTimeLabel
        readingTimeView.isVisible = readingTimeLabel.isNotEmpty()

        val abstractView = findViewById<TextView>(R.id.detail_abstract)
        abstractView.textSize = detailAbstractTextSizeSp(appPrefs.fontSizePreference)
        abstractView.text = abstractText
        abstractView.isVisible = abstractText.isNotEmpty()

        setupButtons(id, title, authors, abstractText, date, source, url)
    }

    @Suppress("LongParameterList")
    private fun setupButtons(
        id: String,
        title: String,
        authors: String,
        abstractText: String,
        date: String,
        source: String,
        url: String
    ) {
        setupSummarizeButton(abstractText)
        setupActionButtons(title, authors, date, source, url)
        setupStarRating(id)

        val saveButton = findViewById<MaterialButton>(R.id.save_button)
        val dao = AppDatabase.getInstance(this).savedItemDao()
        val prefs = AppPreferences(this)
        val noteEditText = findViewById<TextInputEditText>(R.id.note_edit_text)
        val tagsEditText = findViewById<TextInputEditText>(R.id.tags_edit_text)
        val tagsChipGroup = findViewById<ChipGroup>(R.id.tags_chip_group)
        val collectionEditText = findViewById<TextInputEditText>(R.id.collection_edit_text)
        val colorLabelGroup = findViewById<ChipGroup>(R.id.color_label_chip_group)
        val savedOnlyViews = listOf<View>(
            findViewById(R.id.note_divider), findViewById(R.id.note_label),
            findViewById(R.id.note_input_layout), findViewById(R.id.save_note_button),
            findViewById(R.id.tags_label), findViewById(R.id.tags_input_layout),
            findViewById(R.id.save_tags_button), tagsChipGroup,
            findViewById(R.id.collection_label), findViewById(R.id.collection_input_layout),
            findViewById(R.id.save_collection_button),
            findViewById(R.id.color_label_header), colorLabelGroup
        )

        setupColorLabelChips(id, colorLabelGroup, dao)
        setupNoteButton(id, noteEditText, dao)
        setupTagsButton(id, tagsEditText, tagsChipGroup, dao)
        setupCollectionButton(id, collectionEditText, dao)

        executor.execute {
            val savedItem = dao.getById(id)
            val savedState = savedItem != null
            val existingNote = savedItem?.note.orEmpty()
            val existingTags = savedItem?.tags.orEmpty()
            val existingCollection = savedItem?.collection.orEmpty()
            val existingColorLabel = savedItem?.colorLabel.orEmpty()
            runOnUiThread {
                updateSaveButton(saveButton, savedState)
                savedOnlyViews.forEach { it.isVisible = savedState }
                noteEditText.setText(existingNote)
                tagsEditText.setText(existingTags)
                refreshTagChips(tagsChipGroup, parseTags(existingTags))
                collectionEditText.setText(existingCollection)
                refreshColorLabelChips(colorLabelGroup, ColorLabel.fromName(existingColorLabel))
                saveButton.setOnClickListener {
                    val nowSaved = saveButton.tag as? Boolean ?: false
                    hapticConstant(HapticEvent.SAVE, prefs.hapticFeedbackEnabled)
                        ?.let { saveButton.performHapticFeedback(it) }
                    executor.execute {
                        if (nowSaved) {
                            dao.delete(id)
                        } else {
                            dao.insert(SavedItem(id, title, authors, abstractText, date, source, url))
                            prefs.incrementSaveCount(id)
                        }
                        runOnUiThread {
                            val nextSaved = !nowSaved
                            updateSaveButton(saveButton, nextSaved)
                            savedOnlyViews.forEach { it.isVisible = nextSaved }
                            if (!nextSaved) {
                                noteEditText.setText("")
                                tagsEditText.setText("")
                                collectionEditText.setText("")
                            }
                        }
                    }
                }
            }
        }
    }

    private fun setupSummarizeButton(abstractText: String) {
        val summarizeButton = findViewById<MaterialButton>(R.id.summarize_button)
        val summaryCard = findViewById<MaterialCardView>(R.id.summary_card)
        val summaryProgress = findViewById<ProgressBar>(R.id.summary_progress)
        val summaryText = findViewById<TextView>(R.id.summary_text)
        if (abstractText.isBlank()) { summarizeButton.isVisible = false; return }
        summarizeButton.setOnClickListener {
            summarizeButton.isEnabled = false
            summaryCard.isVisible = true
            summaryProgress.isVisible = true
            executor.execute {
                try {
                    val summary = ClaudeApi.summarize(abstractText)
                    runOnUiThread {
                        summaryProgress.isVisible = false
                        summaryText.text = summary
                        summaryText.isVisible = true
                        summarizeButton.isVisible = false
                    }
                } catch (e: Exception) {
                    runOnUiThread {
                        summaryCard.isVisible = false
                        summaryProgress.isVisible = false
                        summarizeButton.isEnabled = true
                        Toast.makeText(this, "Summarization failed: ${e.message}", Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    }

    @Suppress("LongParameterList")
    private fun setupActionButtons(
        title: String,
        authors: String,
        date: String,
        source: String,
        url: String
    ) {
        val prefs = AppPreferences(this)
        val openUrlButton = findViewById<MaterialButton>(R.id.open_url_button)
        if (url.isEmpty()) {
            openUrlButton.isVisible = false
        } else {
            openUrlButton.setOnClickListener {
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            }
        }

        val shareButton = findViewById<MaterialButton>(R.id.share_button)
        if (url.isEmpty()) {
            shareButton.isVisible = false
        } else {
            shareButton.setOnClickListener {
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, title)
                    putExtra(Intent.EXTRA_TEXT, "$title\n$url")
                }
                startActivity(Intent.createChooser(shareIntent, title))
            }
        }

        val copyButton = findViewById<MaterialButton>(R.id.copy_citation_button)
        copyButton.setOnClickListener {
            hapticConstant(HapticEvent.COPY_CITATION, prefs.hapticFeedbackEnabled)
                ?.let { copyButton.performHapticFeedback(it) }
            val citation = formatApaCitation(title, authors, date, source, url)
            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText("citation", citation))
            Toast.makeText(this, R.string.citation_copied, Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupStarRating(id: String) {
        val dao = AppDatabase.getInstance(this).savedItemDao()
        val stars = listOf(
            findViewById<TextView>(R.id.star_1),
            findViewById<TextView>(R.id.star_2),
            findViewById<TextView>(R.id.star_3),
            findViewById<TextView>(R.id.star_4),
            findViewById<TextView>(R.id.star_5)
        )

        fun refresh(rating: Int) {
            stars.forEachIndexed { index, tv ->
                tv.text = if (index < rating) "★" else "☆"
            }
        }

        executor.execute {
            val existing = dao.getById(id)?.rating ?: 0
            runOnUiThread { refresh(existing) }
        }

        stars.forEachIndexed { index, tv ->
            val value = index + 1
            tv.setOnClickListener {
                executor.execute {
                    val current = dao.getById(id)?.rating ?: 0
                    val next = if (current == value) 0 else value
                    if (dao.isSaved(id) > 0) dao.updateRating(id, next)
                    runOnUiThread { refresh(next) }
                }
            }
        }
    }

    private fun setupNoteButton(
        id: String,
        noteEditText: TextInputEditText,
        dao: edu.illinois.cs.cs124.ay2026.project.db.SavedItemDao
    ) {
        findViewById<MaterialButton>(R.id.save_note_button).setOnClickListener {
            val normalized = normalizeNote(noteEditText.text?.toString() ?: "")
            executor.execute {
                dao.updateNote(id, normalized)
                runOnUiThread {
                    noteEditText.setText(normalized)
                    Toast.makeText(this, R.string.note_saved, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun setupTagsButton(
        id: String,
        tagsEditText: TextInputEditText,
        tagsChipGroup: ChipGroup,
        dao: edu.illinois.cs.cs124.ay2026.project.db.SavedItemDao
    ) {
        findViewById<MaterialButton>(R.id.save_tags_button).setOnClickListener {
            val normalized = serializeTags(parseTags(tagsEditText.text?.toString() ?: ""))
            executor.execute {
                dao.updateTags(id, normalized)
                runOnUiThread {
                    tagsEditText.setText(normalized)
                    refreshTagChips(tagsChipGroup, parseTags(normalized))
                    Toast.makeText(this, R.string.tags_saved, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun setupCollectionButton(
        id: String,
        collectionEditText: TextInputEditText,
        dao: edu.illinois.cs.cs124.ay2026.project.db.SavedItemDao
    ) {
        findViewById<MaterialButton>(R.id.save_collection_button).setOnClickListener {
            val normalized = normalizeCollection(collectionEditText.text?.toString() ?: "")
            executor.execute {
                dao.updateCollection(id, normalized)
                runOnUiThread {
                    collectionEditText.setText(normalized)
                    Toast.makeText(this, R.string.collection_saved, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun setupColorLabelChips(
        id: String,
        chipGroup: ChipGroup,
        dao: edu.illinois.cs.cs124.ay2026.project.db.SavedItemDao
    ) {
        val labeled = listOf(ColorLabel.NONE, ColorLabel.RED, ColorLabel.YELLOW,
            ColorLabel.GREEN, ColorLabel.BLUE)
        chipGroup.removeAllViews()
        labeled.forEach { label ->
            chipGroup.addView(Chip(this).apply {
                text = if (label == ColorLabel.NONE) getString(R.string.color_label_none)
                       else label.name.lowercase().replaceFirstChar { it.uppercase() }
                isCheckable = true
                val argb = colorLabelArgb(label)
                if (argb != null) chipBackgroundColor =
                    android.content.res.ColorStateList.valueOf(argb)
                setOnClickListener {
                    executor.execute {
                        dao.updateColorLabel(id, if (label == ColorLabel.NONE) "" else label.name)
                        runOnUiThread { refreshColorLabelChips(chipGroup, label) }
                    }
                }
            })
        }
    }

    private fun refreshColorLabelChips(chipGroup: ChipGroup, current: ColorLabel) {
        for (i in 0 until chipGroup.childCount) {
            val chip = chipGroup.getChildAt(i) as? Chip ?: continue
            val label = when (chip.text.toString().lowercase()) {
                "none", getString(R.string.color_label_none).lowercase() -> ColorLabel.NONE
                else -> runCatching {
                    ColorLabel.valueOf(chip.text.toString().uppercase())
                }.getOrDefault(ColorLabel.NONE)
            }
            chip.isChecked = label == current
        }
    }

    private fun refreshTagChips(chipGroup: ChipGroup, tags: List<String>) {
        chipGroup.removeAllViews()
        chipGroup.isVisible = tags.isNotEmpty()
        tags.forEach { tag ->
            chipGroup.addView(Chip(this).apply { text = tag; isClickable = false })
        }
    }

    private fun updateSaveButton(button: MaterialButton, isSaved: Boolean) {
        button.setText(if (isSaved) R.string.saved else R.string.save)
        button.tag = isSaved
    }

    private fun badgeColorForSource(source: String) = when (source) {
        "arXiv" -> ContextCompat.getColor(this, R.color.source_arxiv)
        "PubMed" -> ContextCompat.getColor(this, R.color.source_pubmed)
        "Materials Project" -> ContextCompat.getColor(this, R.color.source_materials)
        else -> ContextCompat.getColor(this, R.color.blue_700)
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
