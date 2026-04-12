package edu.illinois.cs.cs124.ay2026.project.api;

import edu.illinois.cs.cs124.ay2026.project.model.SearchResult;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import okhttp3.OkHttpClient;

/**
 * Runs searches against all enabled sources in parallel and merges the results.
 * Each source gets its own thread so total latency equals the slowest single source.
 */
public class SearchManager {

    private final ArxivApi arxivApi;
    private final PubMedApi pubMedApi;
    private final MaterialsProjectApi materialsProjectApi;
    private final ExecutorService executor = Executors.newFixedThreadPool(3);

    private boolean arxivEnabled = true;
    private boolean pubMedEnabled = true;
    private boolean materialsProjectEnabled = true;

    public SearchManager(OkHttpClient httpClient, String materialsProjectApiKey) {
        arxivApi = new ArxivApi(httpClient);
        pubMedApi = new PubMedApi(httpClient);
        materialsProjectApi = new MaterialsProjectApi(httpClient, materialsProjectApiKey);
    }

    /** Package-private constructor for testing: accepts pre-built API instances. */
    SearchManager(ArxivApi arxivApi, PubMedApi pubMedApi, MaterialsProjectApi materialsProjectApi) {
        this.arxivApi = arxivApi;
        this.pubMedApi = pubMedApi;
        this.materialsProjectApi = materialsProjectApi;
    }

    /**
     * Searches all enabled sources in parallel. Blocks until all complete.
     * Sources that fail are skipped gracefully — their errors are collected and returned.
     */
    public SearchResult.SearchResults search(String query) {
        List<Callable<List<SearchResult>>> tasks = new ArrayList<>();
        List<SearchResult.Source> enabledSources = new ArrayList<>();

        if (arxivEnabled) {
            tasks.add(() -> arxivApi.search(query));
            enabledSources.add(SearchResult.Source.ARXIV);
        }
        if (pubMedEnabled) {
            tasks.add(() -> pubMedApi.search(query));
            enabledSources.add(SearchResult.Source.PUBMED);
        }
        if (materialsProjectEnabled && !materialsProjectApi.getApiKey().isEmpty()) {
            tasks.add(() -> materialsProjectApi.search(query));
            enabledSources.add(SearchResult.Source.MATERIALS_PROJECT);
        }

        return runTasks(tasks, enabledSources);
    }

    /**
     * Searches all enabled sources in parallel starting at the given offset.
     * Use offset=0 for the first page; increment by 10 for each subsequent page.
     */
    public SearchResult.SearchResults search(String query, int offset) {
        if (offset == 0) return search(query);

        List<Callable<List<SearchResult>>> tasks = new ArrayList<>();
        List<SearchResult.Source> enabledSources = new ArrayList<>();

        if (arxivEnabled) {
            tasks.add(() -> arxivApi.search(query, offset));
            enabledSources.add(SearchResult.Source.ARXIV);
        }
        if (pubMedEnabled) {
            tasks.add(() -> pubMedApi.search(query, offset));
            enabledSources.add(SearchResult.Source.PUBMED);
        }
        if (materialsProjectEnabled && !materialsProjectApi.getApiKey().isEmpty()) {
            tasks.add(() -> materialsProjectApi.search(query, offset));
            enabledSources.add(SearchResult.Source.MATERIALS_PROJECT);
        }

        return runTasks(tasks, enabledSources);
    }

    private SearchResult.SearchResults runTasks(
            List<Callable<List<SearchResult>>> tasks,
            List<SearchResult.Source> enabledSources) {
        List<SearchResult> merged = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        try {
            List<Future<List<SearchResult>>> futures = executor.invokeAll(tasks);
            for (int i = 0; i < futures.size(); i++) {
                try {
                    merged.addAll(futures.get(i).get());
                } catch (Exception e) {
                    errors.add(enabledSources.get(i).name() + ": " + e.getMessage());
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        return new SearchResult.SearchResults(merged, errors);
    }

    public void setArxivEnabled(boolean enabled) {
        arxivEnabled = enabled;
    }

    public void setPubMedEnabled(boolean enabled) {
        pubMedEnabled = enabled;
    }

    public void setMaterialsProjectEnabled(boolean enabled) {
        materialsProjectEnabled = enabled;
    }
}
