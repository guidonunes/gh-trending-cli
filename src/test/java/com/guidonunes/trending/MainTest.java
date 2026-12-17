package com.guidonunes.trending;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import picocli.CommandLine;
import java.io.PrintWriter;
import java.io.StringWriter;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.github.tomakehurst.wiremock.junit5.WireMockRuntimeInfo;
import com.github.tomakehurst.wiremock.junit5.WireMockTest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

import java.net.URI;
import java.net.http.HttpClient;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

@WireMockTest
public class MainTest {
    private final StringWriter output = new StringWriter();
    private final StringWriter errors = new StringWriter();
    private HttpClient httpClient;
    private CommandLine commandLine;

    @BeforeEach
    void setUp(WireMockRuntimeInfo wireMock) {
        httpClient = HttpClient.newHttpClient();
        Clock clock = Clock.fixed(Instant.parse("2026-03-31T12:00:00Z"), ZoneOffset.UTC);

        commandLine = Main.createCommandLine(
                        URI.create(wireMock.getHttpBaseUrl()), httpClient, clock)
                .setOut(new PrintWriter(output, true))
                .setErr(new PrintWriter(errors, true));
    }

    @AfterEach
    void closeHttpClient() {
        httpClient.close();
    }

    @Test
    void useDefaultOptions() {
        stubSearch("2026-03-24T12:00:00Z", "10");

        assertEquals(0, commandLine.execute());
        assertEquals(expectedSingleResult("Last week"), output.toString());
    }

    @Test
    void acceptExplicitOptions() {
        stubSearch("2026-02-28T12:00:00Z", "20");

        assertEquals(0, commandLine.execute("--duration", "MoNtH", "--limit", "20"));
        assertEquals(expectedSingleResult("Last month"), output.toString());
    }

    private void stubSearch(String cutoff, String pageSize) {
        stubFor(get(urlPathEqualTo("/search/repositories"))
                .withQueryParam("q", equalTo("is:public created:>=" + cutoff))
                .withQueryParam("page", equalTo("1"))
                .withQueryParam("per_page", equalTo(pageSize))
                .willReturn(okJson("""
                        {
                          "total_count": 1,
                          "incomplete_results": false,
                          "items": [{
                            "id": 1,
                            "full_name": "example/quiet-cli",
                            "stargazers_count": 428,
                            "description": "A compact terminal reader\\nfor build logs.\\u0007",
                            "language": "Java",
                            "html_url": "https://github.com/example/quiet-cli"
                          }]
                        }
                        """)));
    }

    @ParameterizedTest
    @ValueSource(strings = {"--unknown", "--duration", "--limit"})
    void rejectsUnknownFlagsAndMissingValues(String option) {
        assertUsageError(commandLine.execute(option), option);
    }

    @ParameterizedTest
    @CsvSource({
            "--duration, yesterday",
            "--limit, 0",
            "--limit, 1001",
            "--limit, one"
    })
    void rejectsInvalidValues(String option, String value) {
        assertUsageError(commandLine.execute(option, value), option);
    }

    @Test
    void printsHelp() {
        assertEquals(0, commandLine.execute("--help"));
        assertTrue(output.toString().contains("Usage: trending-repos"));
        assertTrue(output.toString().contains("trending-repos --duration month --limit 20"));
        assertEquals("", errors.toString());
    }

    @Test
    void printsVersion() {
        assertEquals(0, commandLine.execute("--version"));
        assertEquals("0.1.0-SNAPSHOT" + System.lineSeparator(), output.toString());
        assertEquals("", errors.toString());
    }

    @Test
    void reportsSecondaryRateLimitWithoutRetryHeader() {
        stubFor(get(urlPathEqualTo("/search/repositories"))
                .willReturn(aResponse().withStatus(403).withBody("""
                        {"message": "You have exceeded a secondary rate limit."}
                        """)));

        assertEquals(1, commandLine.execute());
        assertEquals("", output.toString());
        assertEquals("GitHub search rate limit reached. Try again later."
                + System.lineSeparator(), errors.toString());
    }

    private void assertUsageError(int exitCode, String option) {
        assertEquals(2, exitCode);
        assertEquals("", output.toString());

        String errorText = errors.toString();
        String firstLine = errorText.lines().findFirst().orElse("");
        assertTrue(firstLine.contains(option), errorText);
        assertTrue(errorText.contains("trending-repos --duration month --limit 20"), errorText);
    }

    private static String expectedSingleResult(String period) {
        return String.join(System.lineSeparator(),
                "New GitHub repositories · " + period + " · 1 result",
                "",
                "1. example/quiet-cli    428 stars    Java",
                "   A compact terminal reader for build logs.",
                "   https://github.com/example/quiet-cli",
                "");
    }

    @Test
    void printsEmptyResultsAndExitsSuccessfully() {
        stubFor(get(urlPathEqualTo("/search/repositories"))
                .withQueryParam("page", equalTo("1"))
                .willReturn(okJson("""
                        {"total_count": 0, "incomplete_results": false, "items": []}
                        """)));

        assertEquals(0, commandLine.execute());
        assertEquals(String.join(System.lineSeparator(),
                "New GitHub repositories · Last week · 0 results",
                "",
                "No repositories found.",
                ""), output.toString());
        assertEquals("", errors.toString());
    }

    @ParameterizedTest
    @CsvSource({
            "30, Wait at least 30 seconds before retrying.",
            "unknown, Try again later."
    })
    void reportsRetryAfterWhenUsable(String headerValue, String expectedAdvice) {
        stubFor(get(urlPathEqualTo("/search/repositories"))
                .willReturn(aResponse().withStatus(429)
                        .withHeader("Retry-After", headerValue)));

        assertRateLimitFailure(expectedAdvice);
    }

    @Test
    void reportsResetTimeWhenQuotaIsExhausted() {
        long reset = Instant.parse("2026-03-31T13:00:00Z").getEpochSecond();

        stubFor(get(urlPathEqualTo("/search/repositories"))
                .willReturn(aResponse().withStatus(403)
                        .withHeader("X-RateLimit-Remaining", "0")
                        .withHeader("X-RateLimit-Reset", Long.toString(reset))));

        assertRateLimitFailure("Wait until 2026-03-31T13:00:00Z for the quota to reset.");
    }

    private void assertRateLimitFailure(String expectedAdvice) {
        assertEquals(1, commandLine.execute());
        assertEquals("", output.toString());
        assertEquals("GitHub search rate limit reached. " + expectedAdvice
                + System.lineSeparator(), errors.toString());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{broken",
            """
            {"total_count": 0, "incomplete_results": false, "items": []}
            {}
            """,
            "null",
            """
            {"total_count": 0, "items": []}
            """,
            """
            {"total_count": null, "incomplete_results": false, "items": []}
            """,
            """
            {"total_count": 1, "incomplete_results": false, "items": [null]}
            """,
            """
            {
              "total_count": 1,
              "incomplete_results": false,
              "items": [{
                "id": 1,
                "full_name": "example/quiet-cli",
                "html_url": "https://github.com/example/quiet-cli"
              }]
            }
            """
    })
    void rejectsInvalidSearchResponse(String body) {
        stubFor(get(urlPathEqualTo("/search/repositories"))
                .willReturn(okJson(body)));

        assertEquals(1, commandLine.execute());
        assertEquals("", output.toString());
        assertEquals("GitHub returned an invalid search response. Try again."
                + System.lineSeparator(), errors.toString());
    }
}
