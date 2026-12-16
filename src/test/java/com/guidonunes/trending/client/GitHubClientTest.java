package com.guidonunes.trending.client;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.guidonunes.trending.model.Repository;
import com.guidonunes.trending.model.SearchResponse;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URLDecoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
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
        String fixture;
        try (InputStream input = getClass().getResourceAsStream("/fixtures/github-search.json")) {
            assertNotNull(input, "Missing GitHub search fixture");
            fixture = new String(input.readAllBytes(), StandardCharsets.UTF_8);
        }

        WireMockServer server = new WireMockServer(wireMockConfig()
                .bindAddress("127.0.0.1")
                .dynamicPort());
        server.start();

        try (HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build()) {
            String searchPath = "/search/repositories";
            server.stubFor(get(urlPathEqualTo(searchPath))
                    .withQueryParam("page", equalTo("1"))
                    .willReturn(okJson(fixture)));
            server.stubFor(get(urlPathEqualTo(searchPath))
                    .withQueryParam("page", equalTo("2"))
                    .willReturn(aResponse().withStatus(503)
                            .withHeader("Retry-After", "30")));

            URI baseUri = URI.create("http://127.0.0.1:" + server.port());
            JsonMapper mapper = JsonMapper.builder()
                    .propertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE)
                    .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                    .build();
            GitHubClient client = new GitHubClient(baseUri, httpClient, mapper);
            Instant cutoff = Instant.parse("2026-02-28T12:00:00Z");

            SearchResponse response = client.fetchPage(cutoff, 1, 20);
            assertEquals(1, response.items().size());
            Repository repository = response.items().getFirst();
            assertEquals("example/quiet-cli", repository.fullName());
            assertEquals(428, repository.stargazersCount());
            assertNull(repository.description());
            assertNull(repository.language());

            server.verify(1, getRequestedFor(urlPathEqualTo(searchPath))
                    .withQueryParam("q", equalTo("is:public created:>=2026-02-28T12:00:00Z"))
                    .withQueryParam("sort", equalTo("stars"))
                    .withQueryParam("order", equalTo("desc"))
                    .withQueryParam("per_page", equalTo("20"))
                    .withQueryParam("page", equalTo("1"))
                    .withHeader("Accept", equalTo("application/vnd.github+json"))
                    .withHeader("User-Agent", equalTo("trending-repos")));

            GitHubHttpException error = assertThrows(GitHubHttpException.class,
                    () -> client.fetchPage(cutoff, 2, 20));

            assertEquals(503, error.statusCode());
            assertEquals("30", error.headers().firstValue("Retry-After").orElseThrow());
            assertEquals("GitHub search returned HTTP 503", error.getMessage());
        } finally {
            server.stop();
        }
    }


}
