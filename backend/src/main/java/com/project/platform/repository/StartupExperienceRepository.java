package com.project.platform.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.project.platform.entity.StartupExperience;

public interface StartupExperienceRepository
        extends JpaRepository<StartupExperience, UUID> {

    List<StartupExperience> findByStartupId(UUID startupId);

    List<StartupExperience> findByStartupIdIn(List<UUID> startupIds);
}