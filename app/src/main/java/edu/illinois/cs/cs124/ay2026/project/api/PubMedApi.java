package edu.illinois.cs.cs124.ay2026.project.api;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import edu.illinois.cs.cs124.ay2026.project.model.SearchResult;
import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

/**
 * Searches the PubMed E-utilities API (https://www.ncbi.nlm.nih.gov/home/develop/api/).
 * Uses the free tier (no API key required for basic use; stays under rate limits).
 */
public class PubMedApi {

    private static final String SEARCH_URL =
            "https://eutils.ncbi.nlm.nih.gov/entrez/eutils/esearch.fcgi"
                    + "?db=pubmed&retmode=json&retmax=10&retstart=%d&sort=relevance&term=%s";
    private static final String FETCH_URL =
            "https://eutils.ncbi.nlm.nih.gov/entrez/eutils/esummary.fcgi"
                    + "?db=pubmed&retmode=json&id=%s";
    private static final String ABSTRACT_URL =
            "https://eutils.ncbi.nlm.nih.gov/entrez/eutils/efetch.fcgi"
                    + "?db=pubmed&retmode=xml&rettype=abstract&id=%s";

    private final OkHttpClient httpClient;

    public PubMedApi(OkHttpClient httpClient) {
        this.httpClient = httpClient;
    }

    public List<SearchResult> search(String query) throws IOException {
        return search(query, 0);
    }

    public List<SearchResult> search(String query, int offset) throws IOException {
        List<String> ids = fetchIds(query, offset);
        if (ids.isEmpty()) {
            return new ArrayList<>();
        }
        List<SearchResult> results = fetchSummaries(ids);
        Map<String, String> abstracts = fetchAbstracts(ids);
        return attachAbstracts(results, abstracts);
    }

    private List<String> fetchIds(String query, int offset) throws IOException {
        String encodedQuery = java.net.URLEncoder.encode(query, "UTF-8");
        String url = String.format(SEARCH_URL, offset, encodedQuery);
        return parseIds(get(url));
    }

    /** Package-private for testing: parses the esearch JSON body into a list of PubMed IDs. */
    List<String> parseIds(String body) {
        List<String> ids = new ArrayList<>();
        JsonObject root = JsonParser.parseString(body).getAsJsonObject();
        JsonObject esearchResult = root.getAsJsonObject("esearchresult");
        if (esearchResult == null || !esearchResult.has("idlist")) {
            return ids;
        }
        JsonArray idList = esearchResult.getAsJsonArray("idlist");
        for (JsonElement el : idList) {
            ids.add(el.getAsString());
        }
        return ids;
    }

    private List<SearchResult> fetchSummaries(List<String> ids) throws IOException {
        String joinedIds = String.join(",", ids);
        String url = String.format(FETCH_URL, joinedIds);
        return parseSummaries(get(url), ids);
    }

    /** Package-private for testing: parses the esummary JSON body into SearchResult objects. */
    List<SearchResult> parseSummaries(String body, List<String> ids) {
        List<SearchResult> results = new ArrayList<>();
        JsonObject root = JsonParser.parseString(body).getAsJsonObject();
        JsonObject resultMap = root.getAsJsonObject("result");
        if (resultMap == null) {
            return results;
        }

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

            String url = "https://pubmed.ncbi.nlm.nih.gov/" + id + "/";
            results.add(new SearchResult(
                    "pubmed_" + id,
                    title,
                    authors.toString(),
                    "",
                    pubDate,
                    url,
                    SearchResult.Source.PUBMED));
        }
        return results;
    }

    private Map<String, String> fetchAbstracts(List<String> ids) throws IOException {
        String url = String.format(ABSTRACT_URL, String.join(",", ids));
        return parseAbstracts(get(url));
    }

    /** Package-private for testing: parses the efetch XML body into a PMID → abstract map. */
    Map<String, String> parseAbstracts(String xml) {
        Map<String, String> abstracts = new HashMap<>();
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(new InputSource(new StringReader(xml)));
            NodeList articles = doc.getElementsByTagName("PubmedArticle");
            for (int i = 0; i < articles.getLength(); i++) {
                Element article = (Element) articles.item(i);
                NodeList pmidNodes = article.getElementsByTagName("PMID");
                if (pmidNodes.getLength() == 0) {
                    continue;
                }
                String pmid = pmidNodes.item(0).getTextContent().trim();
                NodeList abstractNodes = article.getElementsByTagName("AbstractText");
                if (abstractNodes.getLength() == 0) {
                    continue;
                }
                StringBuilder sb = new StringBuilder();
                for (int j = 0; j < abstractNodes.getLength(); j++) {
                    Element abstractEl = (Element) abstractNodes.item(j);
                    String label = abstractEl.getAttribute("Label");
                    String text = abstractEl.getTextContent().trim();
                    if (!text.isEmpty()) {
                        if (sb.length() > 0) {
                            sb.append(" ");
                        }
                        if (!label.isEmpty()) {
                            sb.append(label).append(": ");
                        }
                        sb.append(text);
                    }
                }
                abstracts.put(pmid, sb.toString());
            }
        } catch (Exception e) {
            // Return whatever was parsed successfully; abstract will just be empty for failed ones
        }
        return abstracts;
    }

    private List<SearchResult> attachAbstracts(
            List<SearchResult> results, Map<String, String> abstracts) {
        List<SearchResult> updated = new ArrayList<>(results.size());
        for (SearchResult r : results) {
            // IDs are stored as "pubmed_12345" — strip the prefix to get the raw PMID
            String pmid = r.getId().startsWith("pubmed_") ? r.getId().substring(7) : r.getId();
            String abstractText = abstracts.getOrDefault(pmid, "");
            updated.add(new SearchResult(
                    r.getId(), r.getTitle(), r.getAuthors(), abstractText,
                    r.getPublicationDate(), r.getUrl(), r.getSource()));
        }
        return updated;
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
