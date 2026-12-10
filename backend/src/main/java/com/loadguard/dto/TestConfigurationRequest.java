package com.loadguard.dto;

import java.util.Map;
import java.util.Set;

import com.loadguard.entity.HttpMethodType;
import com.loadguard.entity.WorkloadType;

import jakarta.validation.constraints.*;

public record TestConfigurationRequest(
        @NotBlank @Size(max = 100)
        String name,

        @NotBlank @Size(max = 2048)
        @Pattern(regexp = "^https?://\\S+$", message = "must be an http or https URL")
        String targetUrl,

        @NotNull
        HttpMethodType httpMethod,

        Map<String, String> headers,

        @Size(max = 10000)
        String requestBody,

        @NotNull @Min(100) @Max(60000)
        Integer timeoutMs,

        @NotNull @Min(1) @Max(600)
        Integer durationSeconds,

        @NotNull @Min(1) @Max(500)
        Integer concurrency,

        @NotNull @Min(0) @Max(600)
        Integer rampUpSeconds,

        @NotNull
        WorkloadType workloadType) {

                private static final java.util.regex.Pattern HEADER_NAME =
            java.util.regex.Pattern.compile("^[A-Za-z0-9!#$%&'*+.^_`|~-]+$");
    //private static final Pattern HEADER_NAME = Pattern.compile("^[A-Za-z0-9!#$%&'*+.^_`|~-]+$");
    // Java's HttpClient refuses to set these itself
    private static final Set<String> RESTRICTED_HEADERS =
            Set.of("host", "content-length", "connection", "expect", "upgrade");
    private static final int MAX_HEADERS = 20;
    private static final int MAX_HEADER_VALUE_LENGTH = 1000;

    @AssertTrue(message = "rampUpSeconds must not exceed durationSeconds")
    public boolean isRampUpWithinDuration() {
        if (rampUpSeconds == null || durationSeconds == null) return true; // @NotNull reports those
        return rampUpSeconds <= durationSeconds;
    }

    @AssertTrue(message = "RAMP_UP workload requires rampUpSeconds of at least 1")
    public boolean isRampUpSetWhenRequired() {
        if (workloadType != WorkloadType.RAMP_UP || rampUpSeconds == null) return true;
        return rampUpSeconds >= 1;
    }

    @AssertTrue(message = "GET requests must not have a request body")
    public boolean isBodyAllowedForMethod() {
        if (httpMethod != HttpMethodType.GET) return true;
        return requestBody == null || requestBody.isBlank();
    }

    @AssertTrue(message = "headers must be valid (max 20, legal names, no line breaks, no restricted headers)")
    public boolean isHeadersValid() {
        if (headers == null) return true;
        if (headers.size() > MAX_HEADERS) return false;
        for (Map.Entry<String, String> h : headers.entrySet()) {
            String name = h.getKey();
            String value = h.getValue();
            if (name == null || !HEADER_NAME.matcher(name).matches()) return false;
            if (RESTRICTED_HEADERS.contains(name.toLowerCase())) return false;
            if (value == null || value.length() > MAX_HEADER_VALUE_LENGTH) return false;
            if (value.contains("\r") || value.contains("\n")) return false; // header injection
        }
        return true;
    }
}