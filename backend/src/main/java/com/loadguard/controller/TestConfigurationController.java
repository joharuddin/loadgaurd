package com.loadguard.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.loadguard.dto.TestConfigurationRequest;
import com.loadguard.dto.TestConfigurationResponse;
import com.loadguard.service.TestConfigurationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/tests")
public class TestConfigurationController {

    private final TestConfigurationService service;

    public TestConfigurationController(TestConfigurationService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<TestConfigurationResponse> create(
            @Valid @RequestBody TestConfigurationRequest request) {
        TestConfigurationResponse created = service.create(request);
        return ResponseEntity.created(URI.create("/api/tests/" + created.id())).body(created);
    }

    @GetMapping
    public List<TestConfigurationResponse> list() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public TestConfigurationResponse get(@PathVariable Long id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    public TestConfigurationResponse update(
            @PathVariable Long id, @Valid @RequestBody TestConfigurationRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}