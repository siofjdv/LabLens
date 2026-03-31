package edu.illinois.cs.cs124.ay2026.project;

import android.content.Intent;
import android.os.Bundle;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

/** Home screen — contains the search bar and launches SearchResultsActivity. */
public class MainActivity extends AppCompatActivity {

    public static final String EXTRA_QUERY = "query";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        TextInputEditText searchInput = findViewById(R.id.search_input);
        MaterialButton searchButton = findViewById(R.id.search_button);

        searchButton.setOnClickListener(v -> launchSearch(searchInput));

        searchInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                launchSearch(searchInput);
                return true;
            }
            return false;
        });
    }

    private void launchSearch(TextInputEditText searchInput) {
        String query = searchInput.getText() != null
                ? searchInput.getText().toString().trim()
                : "";
        if (query.isEmpty()) {
            searchInput.setError("Enter a search query");
            return;
        }

        // Dismiss keyboard
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        imm.hideSoftInputFromWindow(searchInput.getWindowToken(), 0);

        Intent intent = new Intent(this, SearchResultsActivity.class);
        intent.putExtra(EXTRA_QUERY, query);
        startActivity(intent);
    }
}
