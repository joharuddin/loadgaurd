package com.loadguard.engine;

public record RequestResult(
        long requestId,
        long startNanos,
        long endNanos,
        int statusCode,      // 0 when no HTTP response was received
        boolean success,
        boolean timedOut,
        String error) {      // null when successful

    public long latencyNanos() {
        return endNanos - startNanos;
    }

    public double latencyMillis() {
        return latencyNanos() / 1_000_000.0;
    }
}