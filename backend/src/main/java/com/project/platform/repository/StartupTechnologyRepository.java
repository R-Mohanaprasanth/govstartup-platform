package com.project.platform.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.project.platform.entity.StartupTechnology;

public interface StartupTechnologyRepository
        extends JpaRepository<StartupTechnology, UUID> {

    List<StartupTechnology> findByStartupId(UUID startupId);

    List<StartupTechnology> findByTechnologyNameIgnoreCase(String technologyName);

    List<StartupTechnology> findByStartup_VerificationStatus(String verificationStatus);
}