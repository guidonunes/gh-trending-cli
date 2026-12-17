package com.guidonunes.trending.formatter;

import com.guidonunes.trending.model.Repository;
import com.guidonunes.trending.model.TimeRange;

import java.util.List;
import java.util.Locale;
import java.util.StringJoiner;

public class ConsoleFormatter {
    private static final int MAX_DESCRIPTION_CODE_POINTS = 72;
    private static final String BOLD = "\u001B[1m";
    private static final String RESET = "\u001B[0m";
    private final boolean boldRepositoryNames;

    public ConsoleFormatter() {
        this(false);
    }

    public ConsoleFormatter(boolean boldRepositoryNames) {
        this.boldRepositoryNames = boldRepositoryNames;
    }

    public String formatEntry(int rank, Repository repository) {
        String name = cleanText(repository.fullName());
        String language = cleanText(repository.language());
        return String.format(
                Locale.ROOT,
                "%d. %s    %d stars    %s%n   %s%n   %s",
                rank,
                boldRepositoryNames ? BOLD + name + RESET : name,
                repository.stargazersCount(),
                language.isEmpty() ? "Unknown" : language,
                formatDescription(repository.description()),
                cleanText(repository.htmlUrl())
        );
    }

    public String formatResults(TimeRange range, List<Repository> repositories) {
        String period = switch (range) {
            case DAY -> "Last day";
            case WEEK -> "Last week";
            case MONTH -> "Last month";
            case YEAR -> "Last year";
        };

        int count = repositories.size();
        String resultLabel = count == 1 ? " result" : " results";
        StringJoiner output = new StringJoiner(System.lineSeparator().repeat(2));
        output.add("New GitHub repositories · " + period + " · " + count + resultLabel);

        if (repositories.isEmpty()) {
            return output.add("No repositories found.").toString();
        }

        int rank = 1;
        for (Repository repository : repositories) {
            output.add(formatEntry(rank, repository));
            rank++;
        }

        return output.toString();
    }

    private static String formatDescription(String value) {
        String description = cleanText(value);
        if (description.isEmpty()) {
            return "No description provided";
        }

        if (description.codePointCount(0, description.length()) <= MAX_DESCRIPTION_CODE_POINTS) {
            return description;
        }
        int end = description.offsetByCodePoints(0, MAX_DESCRIPTION_CODE_POINTS -1);
        return description.substring(0, end).stripTrailing() + "…";
    }


    private static String cleanText(String value) {
        if(value == null) {
            return "";
        }

        return value.replaceAll("(?U)\\s+", " ")
                .replaceAll("\\p{Cc}", "")
                .strip();
    }
}
