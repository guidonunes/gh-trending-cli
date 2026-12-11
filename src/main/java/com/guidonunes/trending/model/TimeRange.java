package com.guidonunes.trending.model;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

public enum TimeRange {
    DAY,
    WEEK,
    MONTH,
    YEAR;
    public Instant cutoff(Instant now) {
        OffsetDateTime utcNow = now.atOffset(ZoneOffset.UTC);

        OffsetDateTime utcCutoff = switch(this) {
          case DAY -> utcNow.minusDays(1);
          case WEEK -> utcNow.minusWeeks(1);
          case MONTH -> utcNow.minusMonths(1);
          case YEAR -> utcNow.minusYears(1);
        };
        return utcCutoff.toInstant();
    }
}
