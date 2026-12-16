package com.guidonunes.trending.client;

import java.io.IOException;
import java.net.http.HttpHeaders;

public class GitHubHttpException extends IOException {
    private final int statusCode;
    private final HttpHeaders headers;

    GitHubHttpException(int statusCode, HttpHeaders headers) {
        super("GitHub search returned HTTP " + statusCode);
        this.statusCode = statusCode;
        this.headers = headers;
    }

    public int statusCode() {
        return statusCode;
    }

    public HttpHeaders headers() {
        return headers;
    }

}
