package com.guidonunes.trending.service;

import java.io.IOException;

public final class IncompleteSearchException extends IOException {
    IncompleteSearchException() {
        super("GitHub returned an incomplete search. Try again.");
    }
}