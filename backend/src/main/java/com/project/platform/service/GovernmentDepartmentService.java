package com.project.platform.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.project.platform.entity.GovernmentDepartment;
import com.project.platform.repository.GovernmentDepartmentRepository;
import com.project.platform.repository.UserRoleRepository;

@Service
@Transactional(readOnly = true)
public class GovernmentDepartmentService {

    private final GovernmentDepartmentRepository departmentRepository;
    private final UserRoleRepository userRoleRepository;
    private final NotificationService notificationService;

    public GovernmentDepartmentService(
            GovernmentDepartmentRepository departmentRepository,
            UserRoleRepository userRoleRepository,
            NotificationService notificationService) {
        this.departmentRepository = departmentRepository;
        this.userRoleRepository = userRoleRepository;
        this.notificationService = notificationService;
    }

    public Optional<GovernmentDepartment> findById(UUID id) {
        return departmentRepository.findById(id);
    }

    public Optional<GovernmentDepartment> findByUserId(UUID userId) {
        return departmentRepository.findByUserId(userId);
    }

    public boolean existsByUserId(UUID userId) {
        return departmentRepository.existsByUserId(userId);
    }

    public List<GovernmentDepartment> findAll() {
        return departmentRepository.findAll();
    }

    public List<GovernmentDepartment> findByVerificationStatus(String status) {
        return departmentRepository.findByVerificationStatus(status);
    }

    public long countByVerificationStatus(String status) {
        return departmentRepository.countByVerificationStatus(status);
    }

    @Transactional
    public GovernmentDepartment save(GovernmentDepartment department) {
        boolean isNewDepartment = department.getId() == null;

        GovernmentDepartment saved = departmentRepository.save(department);

        if (isNewDepartment) {
            String message = saved.getName()
                    + " submitted a new government department profile for verification.";

            userRoleRepository.findByRole_NameAndUser_EnabledTrue("ADMIN")
                    .forEach(userRole -> notificationService.createNotification(
                            userRole.getUser().getId(),
                            "New government department registered",
                            message,
                            "REGISTRATION",
                            "GOVERNMENT_DEPARTMENT",
                            saved.getId()
                    ));
        }

        return saved;
    }
}