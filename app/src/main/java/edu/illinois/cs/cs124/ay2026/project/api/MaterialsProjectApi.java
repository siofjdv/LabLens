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
 * Searches the Materials Project API (https://next-gen.materialsproject.org/api).
 * Requires a free API key set in local.properties as materialsProjectApiKey.
 */
public class MaterialsProjectApi {

    private static final String BASE_URL =
            "https://api.materialsproject.org/materials/summary/"
                    + "?formula=%s&_fields=material_id,formula_pretty,energy_above_hull&_limit=10&_skip=%d";

    private final OkHttpClient httpClient;
    private final String apiKey;

    public MaterialsProjectApi(OkHttpClient httpClient, String apiKey) {
        this.httpClient = httpClient;
        this.apiKey = apiKey != null ? apiKey : "";
    }

    public String getApiKey() {
        return apiKey;
    }

    public List<SearchResult> search(String query) throws IOException {
        return search(query, 0);
    }

    public List<SearchResult> search(String query, int offset) throws IOException {
        String encodedQuery = java.net.URLEncoder.encode(query, "UTF-8");
        String url = String.format(BASE_URL, encodedQuery, offset);

        Request request = new Request.Builder()
                .url(url)
                .header("X-API-KEY", apiKey)
                .build();

        try (Response response = httpClient.newCall(request).execute()) {
            if (response.code() == 401) {
                throw new IOException("Materials Project API key is invalid or missing.");
            }
            if (!response.isSuccessful() || response.body() == null) {
                throw new IOException("Materials Project request failed: " + response.code());
            }
            return parseResponse(response.body().string());
        }
    }

    List<SearchResult> parseResponse(String json) {
        List<SearchResult> results = new ArrayList<>();
        JsonObject root = JsonParser.parseString(json).getAsJsonObject();
        if (!root.has("data")) {
            return results;
        }
        JsonArray data = root.getAsJsonArray("data");
        for (JsonElement el : data) {
            JsonObject item = el.getAsJsonObject();
            String materialId = jsonString(item, "material_id");
            String formula = jsonString(item, "formula_pretty");

            double eAboveHull = item.has("energy_above_hull") && !item.get("energy_above_hull").isJsonNull()
                    ? item.get("energy_above_hull").getAsDouble()
                    : Double.NaN;

            String abstractText = formula + " — material ID: " + materialId;
            if (!Double.isNaN(eAboveHull)) {
                abstractText += String.format(", energy above hull: %.3f eV/atom", eAboveHull);
            }

            String url = "https://next-gen.materialsproject.org/materials/" + materialId;
            results.add(new SearchResult(
                    "mp_" + materialId,
                    formula,
                    "",
                    abstractText,
                    "",
                    url,
                    SearchResult.Source.MATERIALS_PROJECT));
        }
        return results;
    }

    private String jsonString(JsonObject obj, String key) {
        JsonElement el = obj.get(key);
        return (el != null && !el.isJsonNull()) ? el.getAsString() : "";
    }
}
