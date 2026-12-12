package com.guidonunes.trending.client;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpRequest;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

public class GitHubClient {
    static HttpRequest buildSearchRequest(URI baseUri, Instant cutoff, int page, int pageSize) {
        URI uri = buildSearchUri(baseUri, cutoff, page, pageSize);

        return HttpRequest.newBuilder(uri)
                .GET()
                .header("Accept", "application/vnd.github+json")
                .header("User-Agent", "trending-repos")
                .timeout(Duration.ofSeconds(10))
                .build();
    }

    static URI buildSearchUri(URI baseUri, Instant cutoff, int page, int pageSize) {
        Instant wholeSeconds = cutoff.truncatedTo(ChronoUnit.SECONDS);
        String query = "is:public created:>=" + wholeSeconds;
        String encodedQuery = URLEncoder.encode(query, StandardCharsets.UTF_8);

        return baseUri.resolve("/search/repositories?q=" + encodedQuery
                + "&sort=stars&order=desc"
                + "&per_page=" + pageSize
                + "&page=" + page);
    }
}
