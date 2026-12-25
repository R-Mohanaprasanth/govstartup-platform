package com.project.platform.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.project.platform.entity.GovernmentProblem;

public interface GovernmentProblemRepository
        extends JpaRepository<GovernmentProblem, UUID> {

    List<GovernmentProblem> findByDepartmentId(UUID departmentId);

    Optional<GovernmentProblem> findByIdAndDepartmentId(
            UUID problemId, UUID departmentId);

    List<GovernmentProblem> findByStatus(String status);

    List<GovernmentProblem> findByDomainIgnoreCase(String domain);
}