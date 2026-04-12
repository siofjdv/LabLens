package edu.illinois.cs.cs124.ay2026.project

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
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

        loadStats(prefs)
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

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    override fun onDestroy() {
        super.onDestroy()
        executor.shutdownNow()
    }
}
