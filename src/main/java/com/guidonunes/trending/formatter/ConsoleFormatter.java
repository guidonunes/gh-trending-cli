package com.guidonunes.trending.formatter;

import com.guidonunes.trending.model.Repository;

import java.util.Locale;

public class ConsoleFormatter {
    public String formatEntry(int rank, Repository repository) {
        return String.format(
                Locale.ROOT,
                "%d. %s    %d stars    %s%n   %s%n   %s",
                rank,
                repository.fullName(),
                repository.stargazersCount(),
                repository.language(),
                repository.description(),
                repository.htmlUrl()
        );
    }
}
