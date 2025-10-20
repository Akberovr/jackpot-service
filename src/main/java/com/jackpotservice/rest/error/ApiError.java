package com.jackpotservice.rest.error;

import java.time.Instant;

public record ApiError(
        int status,
        String error,
        String message,
        String advice,
        String path,
        Instant timestamp
) {
    public static ApiError of(int status,
                              String error,
                              String message,
                              String advice,
                              String path) {
        return new ApiError(status, error, message, advice, path, Instant.now());
    }
}
