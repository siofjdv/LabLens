package edu.illinois.cs.cs124.ay2026.project.api;

import edu.illinois.cs.cs124.ay2026.project.model.SearchResult;
import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;
import org.xmlpull.v1.XmlPullParserFactory;

/** Searches the arXiv API (https://arxiv.org/help/api). No API key required. */
public class ArxivApi {

    private static final String BASE_URL =
            "https://export.arxiv.org/api/query?search_query=all:%s&start=%d&max_results=10&sortBy=relevance";

    private final OkHttpClient httpClient;

    public ArxivApi(OkHttpClient httpClient) {
        this.httpClient = httpClient;
    }

    public List<SearchResult> search(String query) throws IOException {
        return search(query, 0);
    }

    public List<SearchResult> search(String query, int offset) throws IOException {
        String encodedQuery = java.net.URLEncoder.encode(query, "UTF-8");
        String url = String.format(BASE_URL, encodedQuery, offset);

        Request request = new Request.Builder().url(url).build();
        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful() || response.body() == null) {
                throw new IOException("arXiv request failed: " + response.code());
            }
            return parseAtomFeed(response.body().string());
        }
    }

    private List<SearchResult> parseAtomFeed(String xml) throws IOException {
        List<SearchResult> results = new ArrayList<>();
        try {
            XmlPullParserFactory factory = XmlPullParserFactory.newInstance();
            factory.setNamespaceAware(true);
            XmlPullParser parser = factory.newPullParser();
            parser.setInput(new StringReader(xml));

            String id = null, title = null, summary = null, published = null, url = null;
            StringBuilder authors = new StringBuilder();
            boolean inEntry = false;
            int eventType = parser.getEventType();

            while (eventType != XmlPullParser.END_DOCUMENT) {
                String tagName = parser.getName();

                if (eventType == XmlPullParser.START_TAG) {
                    if ("entry".equals(tagName)) {
                        inEntry = true;
                        id = null;
                        title = null;
                        summary = null;
                        published = null;
                        url = null;
                        authors = new StringBuilder();
                    } else if (inEntry) {
                        switch (tagName) {
                            case "id":
                                url = parser.nextText().trim();
                                id = url.replaceAll(".*/", "");
                                break;
                            case "title":
                                title = parser.nextText().trim().replaceAll("\\s+", " ");
                                break;
                            case "summary":
                                summary = parser.nextText().trim().replaceAll("\\s+", " ");
                                break;
                            case "published":
                                String rawDate = parser.nextText().trim();
                                published = rawDate.length() >= 10 ? rawDate.substring(0, 10) : rawDate;
                                break;
                            case "name":
                                if (authors.length() > 0) {
                                    authors.append(", ");
                                }
                                authors.append(parser.nextText().trim());
                                break;
                        }
                    }
                } else if (eventType == XmlPullParser.END_TAG && "entry".equals(tagName)) {
                    if (id != null && title != null) {
                        results.add(new SearchResult(
                                "arxiv_" + id,
                                title,
                                authors.toString(),
                                summary != null ? summary : "",
                                published != null ? published : "",
                                url != null ? url : "",
                                SearchResult.Source.ARXIV));
                    }
                    inEntry = false;
                }
                eventType = parser.next();
            }
        } catch (XmlPullParserException e) {
            throw new IOException("Failed to parse arXiv response", e);
        }
        return results;
    }
}
