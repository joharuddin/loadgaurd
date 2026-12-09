package com.loadguard.dto;

import java.time.Instant;
import java.util.Map;

import com.loadguard.entity.HttpMethodType;
import com.loadguard.entity.WorkloadType;

public record TestConfigurationResponse(
        Long id,
        String name,
        String targetUrl,
        HttpMethodType httpMethod,
        Map<String, String> headers,
        String requestBody,
        int timeoutMs,
        int durationSeconds,
        int concurrency,
        int rampUpSeconds,
        WorkloadType workloadType,
        Instant createdAt,
        Instant updatedAt) {
}