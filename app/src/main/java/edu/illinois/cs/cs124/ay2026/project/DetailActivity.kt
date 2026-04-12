package edu.illinois.cs.cs124.ay2026.project

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import com.google.android.material.button.MaterialButton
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

        val sourceBadge = findViewById<TextView>(R.id.detail_source_badge)
        sourceBadge.text = source
        (sourceBadge.background.mutate() as GradientDrawable)
            .setColor(badgeColorForSource(source))

        findViewById<TextView>(R.id.detail_title).text = title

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

        val copyCitationButton = findViewById<MaterialButton>(R.id.copy_citation_button)
        copyCitationButton.setOnClickListener {
            val citation = formatApaCitation(title, authors, date, source, url)
            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText("citation", citation))
            Toast.makeText(this, R.string.citation_copied, Toast.LENGTH_SHORT).show()
        }

        val saveButton = findViewById<MaterialButton>(R.id.save_button)
        val dao = AppDatabase.getInstance(this).savedItemDao()
        val prefs = AppPreferences(this)

        // Check saved state on a background thread, then wire up the button
        executor.execute {
            val savedState = dao.isSaved(id) > 0
            runOnUiThread {
                updateSaveButton(saveButton, savedState)
                saveButton.setOnClickListener {
                    val nowSaved = saveButton.tag as? Boolean ?: false
                    executor.execute {
                        if (nowSaved) {
                            dao.delete(id)
                        } else {
                            dao.insert(SavedItem(id, title, authors, abstractText, date, source, url))
                            prefs.incrementSaveCount(id)
                        }
                        runOnUiThread { updateSaveButton(saveButton, !nowSaved) }
                    }
                }
            }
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
