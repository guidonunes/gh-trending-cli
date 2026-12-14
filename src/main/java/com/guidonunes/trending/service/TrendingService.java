package com.guidonunes.trending.service;

import com.guidonunes.trending.client.GitHubClient;
import com.guidonunes.trending.model.Repository;
import com.guidonunes.trending.model.TimeRange;

import java.io.IOException;
import java.time.Clock;
import java.time.Instant;
import java.util.List;

public class TrendingService {
    private final Clock clock;
    private final GitHubClient client;

    public TrendingService(Clock clock, GitHubClient client) {
        this.clock = clock;
        this.client = client;
    }

    public List<Repository> findTrending(TimeRange range, int limit)
    throws IOException, InterruptedException {
        Instant cutoff = range.cutoff(clock.instant());
        int pageSize = Math.min(limit, 100);
        return client.fetchPage(cutoff, 1, pageSize).items();
    }
}
