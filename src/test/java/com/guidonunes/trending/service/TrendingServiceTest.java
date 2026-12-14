package com.guidonunes.trending.service;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.github.tomakehurst.wiremock.junit5.WireMockRuntimeInfo;
import com.github.tomakehurst.wiremock.junit5.WireMockTest;
import com.guidonunes.trending.client.GitHubClient;
import com.guidonunes.trending.model.Repository;
import com.guidonunes.trending.model.SearchResponse;
import com.guidonunes.trending.model.TimeRange;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;

import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.stubFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.verify;
import static org.junit.jupiter.api.Assertions.assertEquals;

@WireMockTest
class TrendingServiceTest {
    private static final String SEARCH_PATH = "/search/repositories";

    private final JsonMapper mapper = JsonMapper.builder()
            .propertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE)
            .build();
    private HttpClient httpClient;
    private TrendingService service;

    @BeforeEach
    void setUp(WireMockRuntimeInfo wireMock) {
        httpClient = HttpClient.newHttpClient();
        GitHubClient client = new GitHubClient(
                URI.create(wireMock.getHttpBaseUrl()), httpClient, mapper);
        Clock clock = Clock.fixed(Instant.parse("2026-03-31T12:00:00Z"), ZoneOffset.UTC);
        service = new TrendingService(clock, client);
    }

    @AfterEach
    void closeHttpClient() {
        httpClient.close();
    }

    @ParameterizedTest
    @CsvSource({"0, 0", "3, 12", "10, 200"})
    void stopsAfterOnePage(int itemCount, long totalCount)
            throws IOException, InterruptedException {
        List<Repository> items = repositories(1, itemCount);
        stubPage(1, 10, totalCount, items);

        assertEquals(items, service.findTrending(TimeRange.WEEK, 10));
        verify(1, getRequestedFor(urlPathEqualTo(SEARCH_PATH)));
    }

    @Test
    void returns101UniqueRepositoriesInServerOrder() throws IOException, InterruptedException {
        List<Repository> firstPage = repositories(1, 100).reversed();

        Repository duplicate = new Repository(
                firstPage.getLast().id(), "example/renamed", null, 428, null,
                "https://github.com/example/renamed"
        );
        List<Repository> secondPage = new ArrayList<>();
        secondPage.add(duplicate);
        secondPage.addAll(repositories(101, 199));

        stubPage(1, 100, 200, firstPage);
        stubPage(2, 100, 200, secondPage);

        List<Repository> expected = new ArrayList<>(firstPage);
        expected.add(secondPage.get(1));

        assertEquals(expected, service.findTrending(TimeRange.WEEK, 101));

        verify(2, getRequestedFor(urlPathEqualTo(SEARCH_PATH)));
        verify(1, getRequestedFor(urlPathEqualTo(SEARCH_PATH))
                .withQueryParam("page", equalTo("1"))
                .withQueryParam("per_page", equalTo("100")));
        verify(1, getRequestedFor(urlPathEqualTo(SEARCH_PATH))
                .withQueryParam("page", equalTo("2"))
                .withQueryParam("per_page", equalTo("100")));
    }


    private void stubPage(int page, int pageSize, long totalCount, List<Repository> items)
            throws IOException {
        String json = mapper.writeValueAsString(new SearchResponse(totalCount, false, items));

        stubFor(get(urlPathEqualTo(SEARCH_PATH))
                .withQueryParam("q", equalTo("is:public created:>=2026-03-24T12:00:00Z"))
                .withQueryParam("page", equalTo(Integer.toString(page)))
                .withQueryParam("per_page", equalTo(Integer.toString(pageSize)))
                .willReturn(okJson(json)));
    }

    private static List<Repository> repositories(int firstId, int lastId) {
        return IntStream.rangeClosed(firstId, lastId)
                .mapToObj(id -> new Repository(id, "example/repo-" + id, null, 428, null,
                        "https://github.com/example/repo-" + id))
                .toList();
    }
}
