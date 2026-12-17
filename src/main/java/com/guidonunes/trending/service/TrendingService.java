package com.guidonunes.trending.service;

import com.guidonunes.trending.client.GitHubClient;
import com.guidonunes.trending.model.Repository;
import com.guidonunes.trending.model.SearchResponse;
import com.guidonunes.trending.model.TimeRange;

import java.io.IOException;
import java.time.Clock;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class TrendingService {
    private final Clock clock;
    private final GitHubClient client;

    private static final int MAX_PAGE_SIZE = 100;
    private static final int MAX_SEARCH_RESULTS = 1_000;

    public TrendingService(Clock clock, GitHubClient client) {
        this.clock = clock;
        this.client = client;
    }

    public List<Repository> findTrending(TimeRange range, int limit)
            throws IOException, InterruptedException {
        if (limit < 1 || limit > MAX_SEARCH_RESULTS) {
            throw new IllegalArgumentException("limit must be between 1 and " + MAX_SEARCH_RESULTS);
        }

        Instant cutoff = range.cutoff(clock.instant());
        int pageSize = Math.min(limit, MAX_PAGE_SIZE);
        Map<Long, Repository> repositoriesById = new LinkedHashMap<>();

        for (int page = 1; (page - 1) * pageSize < MAX_SEARCH_RESULTS; page++) {
            SearchResponse response = client.fetchPage(cutoff, page, pageSize);
            if (response.incompleteResults()) {
                throw new IncompleteSearchException();
            }

            List<Repository> items = response.items();

            for (Repository repository : items) {
                repositoriesById.putIfAbsent(repository.id(), repository);
                if (repositoriesById.size() == limit) {
                    return List.copyOf(repositoriesById.values());
                }
            }

            int positionsCovered = page * pageSize;
            if (items.size() < pageSize || positionsCovered >= response.totalCount()) {
                break;
            }
        }

        return List.copyOf(repositoriesById.values());
    }

}
