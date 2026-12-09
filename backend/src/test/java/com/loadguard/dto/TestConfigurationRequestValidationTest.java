package com.loadguard.dto;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.loadguard.entity.HttpMethodType;
import com.loadguard.entity.WorkloadType;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;

class TestConfigurationRequestValidationTest {

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    @Test
    void validRequestHasNoViolations() {
        var request = new TestConfigurationRequest(
                "Health check", "http://localhost:9090/fast", HttpMethodType.GET,
                Map.of("Accept", "application/json"), null,
                2000, 30, 50, 5, WorkloadType.CONSTANT);

        Set<ConstraintViolation<TestConfigurationRequest>> violations = validator.validate(request);
        assertTrue(violations.isEmpty());
    }

    @Test
    void invalidRequestIsRejected() {
        var request = new TestConfigurationRequest(
                "", "ftp://example.com", HttpMethodType.GET,
                null, null,
                5, 30, 100000, 5, WorkloadType.CONSTANT);

        Set<ConstraintViolation<TestConfigurationRequest>> violations = validator.validate(request);
        // blank name, non-http URL, timeout below 100, concurrency above 500
        assertEquals(4, violations.size());
    }
}