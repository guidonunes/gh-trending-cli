package com.guidonunes.trending.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.guidonunes.trending.model.SearchResponse;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

public class GitHubClient {

    private final URI baseUri;
    private final HttpClient httpClient;
    private final ObjectMapper mapper;

    public GitHubClient(URI baseUri, HttpClient httpClient, ObjectMapper mapper) {
        this.baseUri = baseUri;
        this.httpClient = httpClient;
        this.mapper = mapper;
    }

    public SearchResponse fetchPage(Instant cutoff, int page, int pageSize)
            throws IOException, InterruptedException {
        HttpRequest request = buildSearchRequest(baseUri, cutoff, page, pageSize);
        HttpResponse<String> response = httpClient.send(
                request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8)
        );

        int statusCode = response.statusCode();
        if (statusCode != 200) {
            throw new GitHubHttpException(statusCode, response.headers());
        }

        return mapper.readValue(response.body(), SearchResponse.class);
    }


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
