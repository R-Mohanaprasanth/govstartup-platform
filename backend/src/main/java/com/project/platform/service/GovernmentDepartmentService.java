package com.project.platform.service;

import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.project.platform.entity.GovernmentDepartment;
import com.project.platform.repository.GovernmentDepartmentRepository;

@Service
@Transactional(readOnly = true)
public class GovernmentDepartmentService {

    private final GovernmentDepartmentRepository departmentRepository;

    public GovernmentDepartmentService(
            GovernmentDepartmentRepository departmentRepository) {
        this.departmentRepository = departmentRepository;
    }

    public Optional<GovernmentDepartment> findByUserId(UUID userId) {
        return departmentRepository.findByUserId(userId);
    }

    public boolean existsByUserId(UUID userId) {
        return departmentRepository.existsByUserId(userId);
    }

    @Transactional
    public GovernmentDepartment save(GovernmentDepartment department) {
        return departmentRepository.save(department);
    }
}