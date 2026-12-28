package com.project.platform.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;

import com.project.platform.entity.GovernmentProblem;

public interface GovernmentProblemRepository
        extends JpaRepository<GovernmentProblem, UUID> {

    @Override
    @EntityGraph(attributePaths = {"department"})
    List<GovernmentProblem> findAll();

    List<GovernmentProblem> findByDepartmentId(UUID departmentId);

    Optional<GovernmentProblem> findByIdAndDepartmentId(
            UUID problemId, UUID departmentId);

    List<GovernmentProblem> findByStatus(String status);

    long countByStatus(String status);

    List<GovernmentProblem> findByDomainIgnoreCase(String domain);
}