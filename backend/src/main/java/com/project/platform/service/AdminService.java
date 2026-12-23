package com.project.platform.service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.project.platform.dto.AdminDashboardResponse;
import com.project.platform.dto.AdminUserResponse;
import com.project.platform.dto.AdminVerificationResponse;
import com.project.platform.entity.GovernmentDepartment;
import com.project.platform.entity.Startup;
import com.project.platform.entity.User;
import com.project.platform.repository.UserRoleRepository;

@Service
@Transactional(readOnly = true)
public class AdminService {

    private final UserService userService;
    private final UserRoleRepository userRoleRepository;
    private final GovernmentDepartmentService departmentService;
    private final StartupService startupService;
    private final GovernmentProblemService problemService;

    public AdminService(
            UserService userService,
            UserRoleRepository userRoleRepository,
            GovernmentDepartmentService departmentService,
            StartupService startupService,
            GovernmentProblemService problemService) {
        this.userService = userService;
        this.userRoleRepository = userRoleRepository;
        this.departmentService = departmentService;
        this.startupService = startupService;
        this.problemService = problemService;
    }

    public AdminDashboardResponse getDashboardStats() {
        long totalUsers = userService.findAll().size();
        long governmentDepartments = departmentService.findAll().size();
        long startups = startupService.findAll().size();

        long pendingVerifications =
                departmentService.countByVerificationStatus("PENDING")
                + startupService.countByVerificationStatus("PENDING");

        long totalProblems = problemService.countAll();

        return new AdminDashboardResponse(
                totalUsers,
                governmentDepartments,
                startups,
                pendingVerifications,
                totalProblems);
    }

    public List<AdminUserResponse> getAllUsers() {
        return userService.findAll().stream()
                .map(user -> {
                    String role = userRoleRepository.findByUserId(user.getId())
                            .stream()
                            .findFirst()
                            .map(userRole -> userRole.getRole().getName())
                            .orElse("UNKNOWN");

                    return new AdminUserResponse(
                            user.getId(),
                            user.getFullName(),
                            user.getEmail(),
                            role,
                            Boolean.TRUE.equals(user.getEnabled()),
                            user.getCreatedAt());
                })
                .collect(Collectors.toList());
    }

    @Transactional
    public AdminUserResponse updateUserStatus(
            UUID userId,
            boolean enabled,
            String currentAdminEmail) {

        User user = userService.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));

        if (user.getEmail().equalsIgnoreCase(currentAdminEmail)) {
            throw new IllegalArgumentException(
                    "You cannot change your own account status.");
        }

        String role = userRoleRepository.findByUserId(user.getId())
                .stream()
                .findFirst()
                .map(userRole -> userRole.getRole().getName())
                .orElse("UNKNOWN");

        if ("ADMIN".equals(role)) {
            throw new IllegalArgumentException(
                    "Admin account status cannot be changed here.");
        }

        user = userService.updateEnabledStatus(userId, enabled);

        return new AdminUserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                role,
                Boolean.TRUE.equals(user.getEnabled()),
                user.getCreatedAt());
    }

    public List<AdminVerificationResponse> getAllVerifications() {

        List<AdminVerificationResponse> departments =
                departmentService.findAll().stream()
                        .map(department -> new AdminVerificationResponse(
                                department.getId(),
                                "GOVERNMENT",
                                department.getName(),
                                null,
                                department.getUser().getFullName(),
                                department.getUser().getEmail(),
                                department.getVerificationStatus(),
                                department.getVerificationRemarks(),
                                department.getVerifiedAt()))
                        .collect(Collectors.toList());

        List<AdminVerificationResponse> startups =
                startupService.findAll().stream()
                        .map(startup -> new AdminVerificationResponse(
                                startup.getId(),
                                "STARTUP",
                                startup.getName(),
                                startup.getRegistrationNumber(),
                                startup.getUser().getFullName(),
                                startup.getUser().getEmail(),
                                startup.getVerificationStatus(),
                                startup.getVerificationRemarks(),
                                startup.getVerifiedAt()))
                        .collect(Collectors.toList());

        return Stream.concat(departments.stream(), startups.stream())
                .collect(Collectors.toList());
    }

    @Transactional
    public AdminVerificationResponse updateVerification(
            String type,
            UUID profileId,
            String status,
            String remarks,
            String adminEmail) {

        if (!"GOVERNMENT".equals(type) && !"STARTUP".equals(type)) {
            throw new IllegalArgumentException("Invalid verification profile type.");
        }

        if (!List.of("PENDING", "VERIFIED", "REJECTED").contains(status)) {
            throw new IllegalArgumentException("Invalid verification status.");
        }

        User admin = userService.findByEmail(adminEmail)
                .orElseThrow(() -> new IllegalArgumentException("Admin account not found."));

        Instant verifiedAt = "PENDING".equals(status) ? null : Instant.now();
        UUID verifiedBy = "PENDING".equals(status) ? null : admin.getId();

        if ("GOVERNMENT".equals(type)) {

            GovernmentDepartment department = departmentService.findById(profileId)
                    .orElseThrow(() ->
                            new IllegalArgumentException("Government department not found."));

            department.setVerificationStatus(status);
            department.setVerificationRemarks(remarks);
            department.setVerifiedAt(verifiedAt);
            department.setVerifiedBy(verifiedBy);

            department = departmentService.save(department);

            return new AdminVerificationResponse(
                    department.getId(),
                    "GOVERNMENT",
                    department.getName(),
                    null,
                    department.getUser().getFullName(),
                    department.getUser().getEmail(),
                    department.getVerificationStatus(),
                    department.getVerificationRemarks(),
                    department.getVerifiedAt());
        }

        Startup startup = startupService.findById(profileId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Startup profile not found."));

        startup.setVerificationStatus(status);
        startup.setVerificationRemarks(remarks);
        startup.setVerifiedAt(verifiedAt);
        startup.setVerifiedBy(verifiedBy);

        startup = startupService.save(startup);

        return new AdminVerificationResponse(
                startup.getId(),
                "STARTUP",
                startup.getName(),
                startup.getRegistrationNumber(),
                startup.getUser().getFullName(),
                startup.getUser().getEmail(),
                startup.getVerificationStatus(),
                startup.getVerificationRemarks(),
                startup.getVerifiedAt());
    }
}
