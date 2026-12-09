package com.loadguard.dto;

import java.util.Map;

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
}