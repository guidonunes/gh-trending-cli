package com.guidonunes.trending.cli;

import com.guidonunes.trending.client.GitHubHttpException;
import com.guidonunes.trending.client.InvalidSearchResponseException;
import com.guidonunes.trending.formatter.ConsoleFormatter;
import com.guidonunes.trending.model.Repository;
import com.guidonunes.trending.model.TimeRange;
import com.guidonunes.trending.service.IncompleteSearchException;
import picocli.CommandLine.TypeConversionException;
import picocli.CommandLine.ITypeConverter;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Spec;
import com.guidonunes.trending.service.TrendingService;
import picocli.CommandLine.ExitCode;

import java.io.IOException;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.net.http.HttpHeaders;
import java.net.http.HttpTimeoutException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalLong;
import java.util.concurrent.Callable;


@Command(
       name="trending-repos",
       description = "Find recently created GitHub repositories ranked by stars.",
        mixinStandardHelpOptions = true,
        version = "0.1.0-SNAPSHOT",
        footer = "Try trending-repos --duration month --limit 20"
)
public class TrendingCommand implements Callable<Integer> {
    private final TrendingService service;
    private final ConsoleFormatter formatter;

    public TrendingCommand(TrendingService service, ConsoleFormatter formatter)
    {
        this.service = service;
        this.formatter = formatter;
    }

    @Option(
            names = "--duration",
            paramLabel = "day|week|month|year",
            defaultValue = "week",
            description = "Time window. Defaults to ${DEFAULT-VALUE}."
    )
    private TimeRange duration;

    @Option(
            names = "--limit",
            paramLabel = "N",
            defaultValue = "10",
            description = "Maximum results from 1 to 1000. Defaults to ${DEFAULT-VALUE}.",
            converter = LimitConverter.class
    )
    private int limit;

    @Spec
    private CommandSpec commandSpec;

    @Override
    public Integer call() {
        var commandLine = commandSpec.commandLine();

        try {
            List<Repository> repositories = service.findTrending(duration, limit);
            commandLine.getOut().println(formatter.formatResults(duration, repositories));
            return ExitCode.OK;
        } catch (GitHubHttpException e) {
            commandLine.getErr().println(describeHttpFailure(e));
            return ExitCode.SOFTWARE;
        } catch (HttpTimeoutException e) {
            commandLine.getErr().println("GitHub search timed out. Try again.");
            return ExitCode.SOFTWARE;
        } catch (SocketException | UnknownHostException e) {
            commandLine.getErr().println(
                    "Could not reach GitHub. Check your network connection and try again.");
            return ExitCode.SOFTWARE;
        } catch (InvalidSearchResponseException | IncompleteSearchException e) {
            commandLine.getErr().println(e.getMessage());
            return ExitCode.SOFTWARE;
        } catch (IOException e) {
            commandLine.getErr().println("GitHub search failed.");
            return ExitCode.SOFTWARE;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            commandLine.getErr().println("GitHub search interrupted.");
            return ExitCode.SOFTWARE;
        }
    }

    private static String describeHttpFailure(GitHubHttpException error) {
        if (error.isRateLimited()) {
            return describeRateLimit(error);
        }

        int status = error.statusCode();
        if (status >= 500 && status <= 599) {
            return "GitHub search is unavailable (HTTP " + status + "). Try again later.";
        }

        return switch (status) {
            case 401, 403 -> "GitHub refused the search (HTTP " + status + ").";
            case 400, 422 -> "GitHub rejected the search query (HTTP " + status + ").";
            default -> error.getMessage() + ".";
        };
    }

    private static String describeRateLimit(GitHubHttpException error) {
        HttpHeaders headers = error.headers();
        List<String> guidance = new ArrayList<>();

        OptionalLong retryAfter = nonNegativeHeader(headers, "Retry-After");
        if (retryAfter.isPresent()) {
            long seconds = retryAfter.getAsLong();
            String unit = seconds == 1 ? " second" : " seconds";
            guidance.add("Wait at least " + seconds + unit + " before retrying.");
        }

        if (error.isQuotaExhausted()) {
            long reset = nonNegativeHeader(headers, "X-RateLimit-Reset").orElse(-1);
            if (reset >= 0 && reset <= Instant.MAX.getEpochSecond()) {
                guidance.add("Wait until " + Instant.ofEpochSecond(reset)
                        + " for the quota to reset.");
            }
        }

        String advice = guidance.isEmpty() ? "Try again later." : String.join(" ", guidance);
        return "GitHub search rate limit reached. " + advice;
    }

    private static OptionalLong nonNegativeHeader(HttpHeaders headers, String name) {
        try {
            long value = headers.firstValueAsLong(name).orElse(-1);
            return value >= 0 ? OptionalLong.of(value) : OptionalLong.empty();
        } catch (NumberFormatException e) {
            return OptionalLong.empty();
        }
    }


    private static final class LimitConverter implements ITypeConverter<Integer> {
        private static final String INVALID_LIMIT_MESSAGE =
                "Use an integer from 1 to 1000. GitHub Search returns at most 1000 results.";

        @Override
        public Integer convert(String value) {
            int number;
            try {
                number = Integer.parseInt(value);
            } catch (NumberFormatException e) {
                throw new TypeConversionException(INVALID_LIMIT_MESSAGE);
            }

            if (number < 1 || number > 1000) {
                throw new TypeConversionException(INVALID_LIMIT_MESSAGE);
            }
            return number;
        }
    }
}
