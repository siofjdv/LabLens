package edu.illinois.cs.cs124.ay2026.project;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import edu.illinois.cs.cs124.ay2026.project.model.SearchResult;
import java.util.List;

/** Displays a list of SearchResult objects in the results RecyclerView. */
public class SearchResultsAdapter extends RecyclerView.Adapter<SearchResultsAdapter.ViewHolder> {

    public interface OnResultClickListener {
        void onResultClick(SearchResult result);
    }

    private final List<SearchResult> results;
    private final OnResultClickListener clickListener;

    public SearchResultsAdapter(List<SearchResult> results, OnResultClickListener clickListener) {
        this.results = results;
        this.clickListener = clickListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_search_result, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        SearchResult result = results.get(position);
        holder.bind(result, clickListener);
    }

    @Override
    public int getItemCount() {
        return results.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView sourceBadge;
        private final TextView date;
        private final TextView title;
        private final TextView authors;
        private final TextView abstractSnippet;

        ViewHolder(View itemView) {
            super(itemView);
            sourceBadge = itemView.findViewById(R.id.source_badge);
            date = itemView.findViewById(R.id.result_date);
            title = itemView.findViewById(R.id.result_title);
            authors = itemView.findViewById(R.id.result_authors);
            abstractSnippet = itemView.findViewById(R.id.result_abstract);
        }

        void bind(SearchResult result, OnResultClickListener clickListener) {
            Context context = itemView.getContext();

            sourceBadge.setText(result.getSourceLabel());
            int badgeColor = sourceBadgeColor(context, result.getSource());
            GradientDrawable bg = (GradientDrawable) sourceBadge.getBackground().mutate();
            bg.setColor(badgeColor);

            date.setText(result.getPublicationDate());
            title.setText(result.getTitle());

            String authorText = result.getAuthors();
            authors.setVisibility(authorText.isEmpty() ? View.GONE : View.VISIBLE);
            authors.setText(authorText);

            String abstractText = result.getAbstractText();
            abstractSnippet.setVisibility(abstractText.isEmpty() ? View.GONE : View.VISIBLE);
            abstractSnippet.setText(abstractText);

            itemView.setOnClickListener(v -> clickListener.onResultClick(result));
        }

        private int sourceBadgeColor(Context context, SearchResult.Source source) {
            switch (source) {
                case ARXIV:
                    return ContextCompat.getColor(context, R.color.source_arxiv);
                case PUBMED:
                    return ContextCompat.getColor(context, R.color.source_pubmed);
                case MATERIALS_PROJECT:
                    return ContextCompat.getColor(context, R.color.source_materials);
                default:
                    return ContextCompat.getColor(context, R.color.purple_500);
            }
        }
    }
}
