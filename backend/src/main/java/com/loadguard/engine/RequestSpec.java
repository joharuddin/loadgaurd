package com.loadguard.engine;

import java.net.URI;
import java.time.Duration;
import java.util.Map;

import com.loadguard.entity.TestConfiguration;

public record RequestSpec(URI uri, String method, Map<String, String> headers,
                          String body, Duration timeout) {

    public static RequestSpec from(TestConfiguration c) {
        return new RequestSpec(
                URI.create(c.getTargetUrl()),
                c.getHttpMethod().name(),
                c.getHeaders() == null ? Map.of() : Map.copyOf(c.getHeaders()),
                c.getRequestBody(),
                Duration.ofMillis(c.getTimeoutMs()));
    }
}