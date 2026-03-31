package edu.illinois.cs.cs124.ay2026.project.model;

import androidx.annotation.NonNull;
import java.util.List;

/** A single result returned from any of the supported search sources. */
public class SearchResult {

    public enum Source {
        ARXIV,
        PUBMED,
        MATERIALS_PROJECT
    }

    private final String id;
    private final String title;
    private final String authors;
    private final String abstractText;
    private final String publicationDate;
    private final String url;
    private final Source source;

    public SearchResult(
            String id,
            String title,
            String authors,
            String abstractText,
            String publicationDate,
            String url,
            Source source) {
        this.id = id;
        this.title = title;
        this.authors = authors;
        this.abstractText = abstractText;
        this.publicationDate = publicationDate;
        this.url = url;
        this.source = source;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthors() {
        return authors;
    }

    public String getAbstractText() {
        return abstractText;
    }

    public String getPublicationDate() {
        return publicationDate;
    }

    public String getUrl() {
        return url;
    }

    public Source getSource() {
        return source;
    }

    @NonNull
    public String getSourceLabel() {
        switch (source) {
            case ARXIV:
                return "arXiv";
            case PUBMED:
                return "PubMed";
            case MATERIALS_PROJECT:
                return "Materials Project";
            default:
                return "Unknown";
        }
    }

    /** Bundles a list of results with any per-source errors that occurred during search. */
    public static class SearchResults {
        private final List<SearchResult> results;
        private final List<String> errors;

        public SearchResults(List<SearchResult> results, List<String> errors) {
            this.results = results;
            this.errors = errors;
        }

        public List<SearchResult> getResults() {
            return results;
        }

        public List<String> getErrors() {
            return errors;
        }

        public boolean hasErrors() {
            return !errors.isEmpty();
        }
    }
}
