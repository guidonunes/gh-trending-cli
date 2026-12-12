package com.guidonunes.trending.client;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

public class GitHubClient {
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
