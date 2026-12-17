package com.guidonunes.trending.client;

import com.fasterxml.jackson.databind.DeserializationFeature;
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
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.Locale;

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
            boolean secondaryRateLimitReported =
                    statusCode == 403 && reportsSecondaryRateLimit(response.body());
            throw new GitHubHttpException(statusCode, response.headers(), secondaryRateLimitReported);
        }


        return parseSearchResponse(response.body());
    }

    private SearchResponse parseSearchResponse(String body) throws InvalidSearchResponseException {
        try {
            SearchResponse response = mapper.readerFor(SearchResponse.class)
                    .with(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
                    .with(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES)
                    .readValue(body);
            if(response == null) {
                throw new InvalidSearchResponseException();
            }
            return response;
        } catch (JsonProcessingException e) {
            throw new InvalidSearchResponseException(e);
        }
    }


    private boolean reportsSecondaryRateLimit(String body) {
        try {
            JsonNode error = mapper.readTree(body);
            return error != null && error.path("message").asText("")
                    .toLowerCase(Locale.ROOT)
                    .contains("secondary rate limit");
        } catch (JsonProcessingException e) {
            return false;
        }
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
