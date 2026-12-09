package com.loadguard.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.loadguard.entity.TestConfiguration;

public interface TestConfigurationRepository extends JpaRepository<TestConfiguration, Long> {
}