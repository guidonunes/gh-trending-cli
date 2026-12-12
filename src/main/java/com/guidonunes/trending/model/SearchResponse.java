package com.guidonunes.trending.model;

import java.util.List;

public record SearchResponse(
        long totalCount,
        boolean incompleteResults,
        List<Repository> items
) {
}
