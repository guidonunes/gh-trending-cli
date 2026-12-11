package com.guidonunes.trending.model;

public record Repository(
        long id,
        String fullName,
        String description,
        int stargazerCount,
        String languagem,
        String htmlUrl
) {
}
