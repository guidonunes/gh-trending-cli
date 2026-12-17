package com.guidonunes.trending.cli;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.guidonunes.trending.client.GitHubClient;
import com.guidonunes.trending.formatter.ConsoleFormatter;
import com.guidonunes.trending.model.SearchResponse;
import com.guidonunes.trending.service.TrendingService;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import picocli.CommandLine;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.net.ConnectException;
import java.net.URI;
import java.net.UnknownHostException;
import java.net.http.HttpClient;
import java.net.http.HttpConnectTimeoutException;
import java.net.http.HttpTimeoutException;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TrendingCommandTest {
    static Stream<Arguments> transportFailures() {
        String timeout = "GitHub search timed out. Try again.";
        String unreachable = "Could not reach GitHub. Check your network connection and try again.";

        return Stream.of(
                Arguments.of(new HttpTimeoutException("fixture timeout"), timeout),
                Arguments.of(new HttpConnectTimeoutException("fixture connect timeout"), timeout),
                Arguments.of(new ConnectException("fixture refusal"), unreachable),
                Arguments.of(new UnknownHostException("fixture DNS failure"), unreachable),
                Arguments.of(new IOException("fixture details"), "GitHub search failed."),
                Arguments.of(new InterruptedException("fixture interruption"),
                        "GitHub search interrupted.")
        );
    }

    @ParameterizedTest
    @MethodSource("transportFailures")
    void reportsTransportFailure(Exception failure, String expectedError) {
        try (HttpClient httpClient = HttpClient.newHttpClient()) {
            GitHubClient client = new GitHubClient(
                    URI.create("http://127.0.0.1"), httpClient, new ObjectMapper()) {
                @Override
                public SearchResponse fetchPage(Instant cutoff, int page, int pageSize)
                        throws IOException, InterruptedException {
                    if (failure instanceof IOException ioFailure) {
                        throw ioFailure;
                    }
                    throw (InterruptedException) failure;
                }
            };

            Clock clock = Clock.fixed(Instant.parse("2026-03-31T12:00:00Z"), ZoneOffset.UTC);
            TrendingService service = new TrendingService(clock, client);
            StringWriter output = new StringWriter();
            StringWriter errors = new StringWriter();

            CommandLine command = new CommandLine(new TrendingCommand(service, new ConsoleFormatter()))
                    .setCaseInsensitiveEnumValuesAllowed(true)
                    .setOut(new PrintWriter(output, true))
                    .setErr(new PrintWriter(errors, true));

            try {
                assertEquals(1, command.execute());
                assertEquals("", output.toString());
                assertEquals(expectedError + System.lineSeparator(), errors.toString());
                assertEquals(failure instanceof InterruptedException,
                        Thread.currentThread().isInterrupted());
            } finally {
                Thread.interrupted();
            }
        }
    }
}