package edu.illinois.cs.cs124.ay2026.project.api;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import edu.illinois.cs.cs124.ay2026.project.model.SearchResult;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

/**
 * Searches the PubMed E-utilities API (https://www.ncbi.nlm.nih.gov/home/develop/api/).
 * Uses the free tier (no API key required for basic use; stays under rate limits).
 */
public class PubMedApi {

    private static final String SEARCH_URL =
            "https://eutils.ncbi.nlm.nih.gov/entrez/eutils/esearch.fcgi"
                    + "?db=pubmed&retmode=json&retmax=10&sort=relevance&term=%s";
    private static final String FETCH_URL =
            "https://eutils.ncbi.nlm.nih.gov/entrez/eutils/esummary.fcgi"
                    + "?db=pubmed&retmode=json&id=%s";

    private final OkHttpClient httpClient;

    public PubMedApi(OkHttpClient httpClient) {
        this.httpClient = httpClient;
    }

    public List<SearchResult> search(String query) throws IOException {
        List<String> ids = fetchIds(query);
        if (ids.isEmpty()) {
            return new ArrayList<>();
        }
        return fetchSummaries(ids);
    }

    private List<String> fetchIds(String query) throws IOException {
        String encodedQuery = java.net.URLEncoder.encode(query, "UTF-8");
        String url = String.format(SEARCH_URL, encodedQuery);

        String body = get(url);
        List<String> ids = new ArrayList<>();
        JsonObject root = JsonParser.parseString(body).getAsJsonObject();
        JsonArray idList = root.getAsJsonObject("esearchresult").getAsJsonArray("idlist");
        for (JsonElement el : idList) {
            ids.add(el.getAsString());
        }
        return ids;
    }

    private List<SearchResult> fetchSummaries(List<String> ids) throws IOException {
        String joinedIds = String.join(",", ids);
        String url = String.format(FETCH_URL, joinedIds);

        String body = get(url);
        List<SearchResult> results = new ArrayList<>();

        JsonObject root = JsonParser.parseString(body).getAsJsonObject();
        JsonObject resultMap = root.getAsJsonObject("result");

        for (String id : ids) {
            if (!resultMap.has(id)) {
                continue;
            }
            JsonObject item = resultMap.getAsJsonObject(id);

            String title = jsonString(item, "title");
            String pubDate = jsonString(item, "pubdate");

            StringBuilder authors = new StringBuilder();
            if (item.has("authors")) {
                for (JsonElement authorEl : item.getAsJsonArray("authors")) {
                    JsonObject author = authorEl.getAsJsonObject();
                    if (authors.length() > 0) {
                        authors.append(", ");
                    }
                    authors.append(jsonString(author, "name"));
                }
            }

            String url2 = "https://pubmed.ncbi.nlm.nih.gov/" + id + "/";
            results.add(new SearchResult(
                    "pubmed_" + id,
                    title,
                    authors.toString(),
                    "",
                    pubDate,
                    url2,
                    SearchResult.Source.PUBMED));
        }
        return results;
    }

    private String get(String url) throws IOException {
        Request request = new Request.Builder().url(url).build();
        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful() || response.body() == null) {
                throw new IOException("PubMed request failed: " + response.code());
            }
            return response.body().string();
        }
    }

    private String jsonString(JsonObject obj, String key) {
        JsonElement el = obj.get(key);
        return (el != null && !el.isJsonNull()) ? el.getAsString() : "";
    }
}
