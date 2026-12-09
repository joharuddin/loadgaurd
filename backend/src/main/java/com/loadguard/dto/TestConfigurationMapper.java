package com.loadguard.dto;

import java.util.HashMap;

import com.loadguard.entity.TestConfiguration;

public final class TestConfigurationMapper {

    private TestConfigurationMapper() {}

    public static TestConfiguration toEntity(TestConfigurationRequest r) {
        TestConfiguration e = new TestConfiguration();
        e.setName(r.name());
        e.setTargetUrl(r.targetUrl());
        e.setHttpMethod(r.httpMethod());
        e.setHeaders(r.headers() == null ? new HashMap<>() : new HashMap<>(r.headers()));
        e.setRequestBody(r.requestBody());
        e.setTimeoutMs(r.timeoutMs());
        e.setDurationSeconds(r.durationSeconds());
        e.setConcurrency(r.concurrency());
        e.setRampUpSeconds(r.rampUpSeconds());
        e.setWorkloadType(r.workloadType());
        return e;
    }

    public static TestConfigurationResponse toResponse(TestConfiguration e) {
        return new TestConfigurationResponse(
                e.getId(), e.getName(), e.getTargetUrl(), e.getHttpMethod(),
                e.getHeaders(), e.getRequestBody(), e.getTimeoutMs(),
                e.getDurationSeconds(), e.getConcurrency(), e.getRampUpSeconds(),
                e.getWorkloadType(), e.getCreatedAt(), e.getUpdatedAt());
    }
        public static void updateEntity(TestConfiguration e, TestConfigurationRequest r) {
        e.setName(r.name());
        e.setTargetUrl(r.targetUrl());
        e.setHttpMethod(r.httpMethod());
        e.setHeaders(r.headers() == null ? new HashMap<>() : new HashMap<>(r.headers()));
        e.setRequestBody(r.requestBody());
        e.setTimeoutMs(r.timeoutMs());
        e.setDurationSeconds(r.durationSeconds());
        e.setConcurrency(r.concurrency());
        e.setRampUpSeconds(r.rampUpSeconds());
        e.setWorkloadType(r.workloadType());
    }
}