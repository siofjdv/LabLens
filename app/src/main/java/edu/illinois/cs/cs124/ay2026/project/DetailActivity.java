package edu.illinois.cs.cs124.ay2026.project;

import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.google.android.material.button.MaterialButton;

/** Full metadata view for a single search result. */
public class DetailActivity extends AppCompatActivity {

    public static final String EXTRA_TITLE = "title";
    public static final String EXTRA_AUTHORS = "authors";
    public static final String EXTRA_ABSTRACT = "abstract";
    public static final String EXTRA_DATE = "date";
    public static final String EXTRA_SOURCE = "source";
    public static final String EXTRA_URL = "url";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        Intent intent = getIntent();
        String title = intent.getStringExtra(EXTRA_TITLE);
        String authors = intent.getStringExtra(EXTRA_AUTHORS);
        String abstractText = intent.getStringExtra(EXTRA_ABSTRACT);
        String date = intent.getStringExtra(EXTRA_DATE);
        String source = intent.getStringExtra(EXTRA_SOURCE);
        String url = intent.getStringExtra(EXTRA_URL);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(source);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        TextView sourceBadge = findViewById(R.id.detail_source_badge);
        sourceBadge.setText(source);
        int badgeColor = badgeColorForSource(source);
        GradientDrawable bg = (GradientDrawable) sourceBadge.getBackground().mutate();
        bg.setColor(badgeColor);

        ((TextView) findViewById(R.id.detail_title)).setText(title);

        TextView authorsView = findViewById(R.id.detail_authors);
        if (authors == null || authors.isEmpty()) {
            authorsView.setVisibility(View.GONE);
        } else {
            authorsView.setText(authors);
        }

        TextView dateView = findViewById(R.id.detail_date);
        if (date == null || date.isEmpty()) {
            dateView.setVisibility(View.GONE);
        } else {
            dateView.setText(date);
        }

        TextView abstractView = findViewById(R.id.detail_abstract);
        if (abstractText == null || abstractText.isEmpty()) {
            abstractView.setVisibility(View.GONE);
        } else {
            abstractView.setText(abstractText);
        }

        MaterialButton openUrlButton = findViewById(R.id.open_url_button);
        if (url == null || url.isEmpty()) {
            openUrlButton.setVisibility(View.GONE);
        } else {
            openUrlButton.setOnClickListener(v -> {
                Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                startActivity(browserIntent);
            });
        }
    }

    private int badgeColorForSource(String source) {
        if ("arXiv".equals(source)) {
            return ContextCompat.getColor(this, R.color.source_arxiv);
        } else if ("PubMed".equals(source)) {
            return ContextCompat.getColor(this, R.color.source_pubmed);
        } else if ("Materials Project".equals(source)) {
            return ContextCompat.getColor(this, R.color.source_materials);
        }
        return ContextCompat.getColor(this, R.color.purple_500);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
