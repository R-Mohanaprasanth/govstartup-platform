package com.project.platform.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.project.platform.entity.MatchingWeightConfiguration;

public interface MatchingWeightConfigurationRepository
        extends JpaRepository<MatchingWeightConfiguration, UUID> {

    Optional<MatchingWeightConfiguration> findByActiveTrue();
}