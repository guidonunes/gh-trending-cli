package com.guidonunes.trending.model;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TimeRangeTest {
    @ParameterizedTest
    @CsvSource({
            "DAY,   2026-03-31T12:00:00Z, 2026-03-30T12:00:00Z",
            "WEEK,  2026-03-31T12:00:00Z, 2026-03-24T12:00:00Z",
            "MONTH, 2026-03-31T12:00:00Z, 2026-02-28T12:00:00Z",
            "YEAR,  2026-03-31T12:00:00Z, 2025-03-31T12:00:00Z",
            "YEAR,  2024-02-29T09:15:30Z, 2023-02-28T09:15:30Z"
    })
    void calculatesUtcCutoff(TimeRange range, Instant now, Instant expected) {
        assertEquals(expected, range.cutoff(now));
    }
}