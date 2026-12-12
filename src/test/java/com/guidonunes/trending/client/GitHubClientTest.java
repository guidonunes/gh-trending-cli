package com.guidonunes.trending.client;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.guidonunes.trending.model.SearchResponse;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URLDecoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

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

    @Test
    void fetchesSuccessfulPageAndRejectsHttpError() throws IOException, InterruptedException {
        byte[] fixture;
        try (InputStream input = getClass().getResourceAsStream("/fixtures/github-search.json")) {
            assertNotNull(input, "Missing GitHub search fixture");
            fixture = input.readAllBytes();
        }

        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/search/repositories", exchange -> {
            try (exchange) {
                if (exchange.getRequestURI().getRawQuery().endsWith("&page=1")) {
                    exchange.sendResponseHeaders(200, fixture.length);
                    exchange.getResponseBody().write(fixture);
                } else {
                    exchange.sendResponseHeaders(503, -1);
                }
            }
        });
        server.start();

        try (HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build()) {
            URI baseUri = URI.create("http://127.0.0.1:" + server.getAddress().getPort());
            JsonMapper mapper = JsonMapper.builder()
                    .propertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE)
                    .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                    .build();
            GitHubClient client = new GitHubClient(baseUri, httpClient, mapper);
            Instant cutoff = Instant.parse("2026-02-28T12:00:00Z");

            SearchResponse response = client.fetchPage(cutoff, 1, 20);
            assertEquals("example/quiet-cli", response.items().getFirst().fullName());

            IOException error = assertThrows(IOException.class,
                    () -> client.fetchPage(cutoff, 2, 20));
            assertEquals("GitHub search returned HTTP 503", error.getMessage());
        } finally {
            server.stop(0);
        }
    }


}
