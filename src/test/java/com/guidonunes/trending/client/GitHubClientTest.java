package com.guidonunes.trending.client;

import org.junit.jupiter.api.Test;

import java.net.URI;
import java.net.URLDecoder;
import java.net.http.HttpRequest;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class GitHubClientTest {
    @Test
    void buildsSearchUriWithEncodedCutoffAndPaging() {
        URI baseUri = URI.create("http://localhost:8089");
        Instant cutoff = Instant.parse("2026-02-28T12:00:00.987Z");

        URI uri = GitHubClient.buildSearchUri(baseUri, cutoff, 2, 100);

        assertEquals("http", uri.getScheme());
        assertEquals("localhost:8089", uri.getAuthority());
        assertEquals("/search/repositories", uri.getPath());

        String decodedQuery = URLDecoder.decode(uri.getRawQuery(), StandardCharsets.UTF_8);
        assertEquals(
                "q=is:public created:>=2026-02-28T12:00:00Z"
                        + "&sort=stars&order=desc&per_page=100&page=2",
                decodedQuery
        );
    }

    @Test
    void buildsGetRequestWithGitHubHeadersAndTimeout() {
        URI baseUri = URI.create("http://localhost:8089");
        Instant cutoff = Instant.parse("2026-02-28T12:00:00Z");

        HttpRequest request = GitHubClient.buildSearchRequest(baseUri, cutoff, 1, 20);

        assertEquals(GitHubClient.buildSearchUri(baseUri, cutoff, 1, 20), request.uri());
        assertEquals("GET", request.method());
        assertEquals("application/vnd.github+json",
                request.headers().firstValue("Accept").orElseThrow());
        assertEquals("trending-repos",
                request.headers().firstValue("User-Agent").orElseThrow());
        assertEquals(Duration.ofSeconds(10), request.timeout().orElseThrow());
    }
}
