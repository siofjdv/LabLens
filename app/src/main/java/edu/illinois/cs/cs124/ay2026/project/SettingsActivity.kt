package edu.illinois.cs.cs124.ay2026.project

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.switchmaterial.SwitchMaterial

/** Lets the user choose which sources are included in searches by default. */
class SettingsActivity : AppCompatActivity() {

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
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
