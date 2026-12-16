package com.guidonunes.trending;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.guidonunes.trending.cli.TrendingCommand;
import com.guidonunes.trending.client.GitHubClient;
import com.guidonunes.trending.formatter.ConsoleFormatter;
import com.guidonunes.trending.service.TrendingService;
import picocli.CommandLine;

import java.io.Console;
import java.net.URI;
import java.net.http.HttpClient;
import java.time.Clock;
import java.time.Duration;

public class Main {
    public static void main(String[] args) {
        int exitCode;
        try (HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build()) {
            exitCode = createCommandLine(URI.create("https://api.github.com"),
                    httpClient, Clock.systemUTC()).execute(args);
        }

        if (exitCode != 0) {
            System.exit(exitCode);
        }
    }

    static CommandLine createCommandLine(URI baseUri, HttpClient httpClient, Clock clock) {
        JsonMapper mapper = JsonMapper.builder()
                .propertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE)
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .build();
        GitHubClient client = new GitHubClient(baseUri, httpClient, mapper);
        TrendingService service = new TrendingService(clock, client);

        ConsoleFormatter formatter = new ConsoleFormatter();
        return new CommandLine(new TrendingCommand(service, formatter))
                .setCaseInsensitiveEnumValuesAllowed(true);
    }
}
