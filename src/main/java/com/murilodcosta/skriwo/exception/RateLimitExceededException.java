package com.murilodcosta.skriwo.exception;

import lombok.Getter;

@Getter
public class RateLimitExceededException extends RuntimeException {

    private final long retryAfterSeconds;

    public RateLimitExceededException(long retryAfterSeconds) {
        super("Rate limit exceeded. Please wait " + retryAfterSeconds + " seconds before retrying.");
        this.retryAfterSeconds = retryAfterSeconds;
    }
}
