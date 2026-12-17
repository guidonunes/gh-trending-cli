package com.guidonunes.trending.client;

import java.io.IOException;
import java.net.http.HttpHeaders;

public class GitHubHttpException extends IOException {
    private final int statusCode;
    private final HttpHeaders headers;
    private final boolean secondaryRateLimitReported;

    GitHubHttpException(int statusCode, HttpHeaders headers, boolean secondaryRateLimitReported) {
        super("GitHub search returned HTTP " + statusCode);
        this.statusCode = statusCode;
        this.headers = headers;
        this.secondaryRateLimitReported = secondaryRateLimitReported;
    }

    public int statusCode() {
        return statusCode;
    }

    public HttpHeaders headers() {
        return headers;
    }

    public boolean isRateLimited() {
        return statusCode == 429
                || (statusCode == 403 && (isQuotaExhausted()
                || headers.firstValue("Retry-After").isPresent()
                || secondaryRateLimitReported));
    }

    public boolean isQuotaExhausted() {
        return "0".equals(headers.firstValue("X-RateLimit-Remaining").orElse(""));
    }
}
