package com.guidonunes.trending.client;

import java.io.IOException;

public final class InvalidSearchResponseException extends IOException {
    InvalidSearchResponseException() {
        this(null);
    }

    InvalidSearchResponseException(Throwable cause) {
        super("GitHub returned an invalid search response. Try again.", cause);
    }
}
