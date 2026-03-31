package edu.illinois.cs.cs124.ay2026.project;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.snackbar.Snackbar;
import edu.illinois.cs.cs124.ay2026.project.api.SearchManager;
import edu.illinois.cs.cs124.ay2026.project.model.SearchResult;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import okhttp3.OkHttpClient;

/** Displays ranked search results from all active sources. */
public class SearchResultsActivity extends AppCompatActivity {

    public static final String EXTRA_RESULT = "search_result";

    private ProgressBar progressBar;
    private TextView emptyState;
    private RecyclerView recyclerView;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private SearchManager searchManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search_results);

        progressBar = findViewById(R.id.progress_bar);
        emptyState = findViewById(R.id.empty_state);
        recyclerView = findViewById(R.id.results_recycler);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Read the Materials Project API key from BuildConfig (set in local.properties)
        String mpApiKey = BuildConfig.MATERIALS_PROJECT_API_KEY;

        OkHttpClient httpClient = new OkHttpClient();
        searchManager = new SearchManager(httpClient, mpApiKey);

        String query = getIntent().getStringExtra(MainActivity.EXTRA_QUERY);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(query);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        runSearch(query);
    }

    private void runSearch(String query) {
        showLoading();

        executor.execute(() -> {
            SearchResult.SearchResults searchResults = searchManager.search(query);

            runOnUiThread(() -> {
                hideLoading();

                if (searchResults.getResults().isEmpty()) {
                    emptyState.setVisibility(View.VISIBLE);
                } else {
                    SearchResultsAdapter adapter = new SearchResultsAdapter(
                            searchResults.getResults(),
                            result -> openDetail(result));
                    recyclerView.setAdapter(adapter);
                }

                if (searchResults.hasErrors()) {
                    String errorMsg = "Some sources failed: "
                            + String.join(", ", searchResults.getErrors());
                    Snackbar.make(recyclerView, errorMsg, Snackbar.LENGTH_LONG).show();
                }
            });
        });
    }

    private void openDetail(SearchResult result) {
        Intent intent = new Intent(this, DetailActivity.class);
        intent.putExtra(EXTRA_RESULT, result.getId());
        intent.putExtra(DetailActivity.EXTRA_TITLE, result.getTitle());
        intent.putExtra(DetailActivity.EXTRA_AUTHORS, result.getAuthors());
        intent.putExtra(DetailActivity.EXTRA_ABSTRACT, result.getAbstractText());
        intent.putExtra(DetailActivity.EXTRA_DATE, result.getPublicationDate());
        intent.putExtra(DetailActivity.EXTRA_SOURCE, result.getSourceLabel());
        intent.putExtra(DetailActivity.EXTRA_URL, result.getUrl());
        startActivity(intent);
    }

    private void showLoading() {
        progressBar.setVisibility(View.VISIBLE);
        recyclerView.setVisibility(View.GONE);
        emptyState.setVisibility(View.GONE);
    }

    private void hideLoading() {
        progressBar.setVisibility(View.GONE);
        recyclerView.setVisibility(View.VISIBLE);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdownNow();
    }
}
