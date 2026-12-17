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
import java.util.ArrayList;

public class Main {
    public static void main(String[] args) {
        Console console = System.console();
        int exitCode;
        try (HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build()) {
            CommandLine commandLine = createCommandLine(
                    URI.create("https://api.github.com"), httpClient, Clock.systemUTC(), console != null);
            exitCode = execute(commandLine, args, console);
        }

        if (exitCode != 0) {
            System.exit(exitCode);
        }
    }

    private static int execute(CommandLine commandLine, String[] args, Console console) {
        if (args.length != 0 || console == null) {
            return commandLine.execute(args);
        }

        console.printf("GitHub Trending Repos%n%n");

        String duration = console.readLine("Time window (day, week, month, year) [week]: ");
        if (duration == null) {
            return CommandLine.ExitCode.OK;
        }

        String limit = console.readLine("Maximum results (1–1000) [10]: ");
        if (limit == null) {
            return CommandLine.ExitCode.OK;
        }

        var searchArgs = new ArrayList<String>();
        if (!duration.isBlank()) {
            searchArgs.add("--duration=" + duration.strip());
        }
        if (!limit.isBlank()) {
            searchArgs.add("--limit=" + limit.strip());
        }

        return commandLine.execute(searchArgs.toArray(String[]::new));
    }

    static CommandLine createCommandLine(URI baseUri, HttpClient httpClient, Clock clock) {
        return createCommandLine(baseUri, httpClient, clock, false);
    }

    private static CommandLine createCommandLine(
            URI baseUri, HttpClient httpClient, Clock clock, boolean boldRepositoryNames) {
        JsonMapper mapper = JsonMapper.builder()
                .propertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE)
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .build();
        GitHubClient client = new GitHubClient(baseUri, httpClient, mapper);
        TrendingService service = new TrendingService(clock, client);

        ConsoleFormatter formatter = new ConsoleFormatter(boldRepositoryNames);
        return new CommandLine(new TrendingCommand(service, formatter))
                .setCaseInsensitiveEnumValuesAllowed(true);
    }
}
