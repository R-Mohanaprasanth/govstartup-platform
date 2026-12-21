package com.project.platform.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.project.platform.entity.GovernmentDepartment;

public interface GovernmentDepartmentRepository
        extends JpaRepository<GovernmentDepartment, UUID> {

    Optional<GovernmentDepartment> findByUserId(UUID userId);

    boolean existsByUserId(UUID userId);
}