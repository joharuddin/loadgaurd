package com.loadguard.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.loadguard.dto.TestConfigurationMapper;
import com.loadguard.dto.TestConfigurationRequest;
import com.loadguard.dto.TestConfigurationResponse;
import com.loadguard.entity.TestConfiguration;
import com.loadguard.exception.ResourceNotFoundException;
import com.loadguard.repository.TestConfigurationRepository;

@Service
public class TestConfigurationService {

    private final TestConfigurationRepository repository;

    public TestConfigurationService(TestConfigurationRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public TestConfigurationResponse create(TestConfigurationRequest request) {
        TestConfiguration saved = repository.save(TestConfigurationMapper.toEntity(request));
        return TestConfigurationMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<TestConfigurationResponse> findAll() {
        return repository.findAll().stream()
                .map(TestConfigurationMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public TestConfigurationResponse findById(Long id) {
        return TestConfigurationMapper.toResponse(getOrThrow(id));
    }

    @Transactional
    public TestConfigurationResponse update(Long id, TestConfigurationRequest request) {
        TestConfiguration entity = getOrThrow(id);
        TestConfigurationMapper.updateEntity(entity, request);
        return TestConfigurationMapper.toResponse(entity);
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(getOrThrow(id));
    }

    private TestConfiguration getOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Test configuration " + id + " not found"));
    }
}