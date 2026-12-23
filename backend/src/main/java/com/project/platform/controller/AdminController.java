package com.project.platform.controller;

import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.project.platform.dto.AdminDashboardResponse;
import com.project.platform.dto.AdminUserResponse;
import com.project.platform.dto.AdminVerificationRequest;
import com.project.platform.dto.AdminVerificationResponse;
import com.project.platform.service.AdminService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<AdminDashboardResponse> getDashboardStats() {
        return ResponseEntity.ok(adminService.getDashboardStats());
    }

    @GetMapping("/users")
    public ResponseEntity<List<AdminUserResponse>> getAllUsers() {
        return ResponseEntity.ok(adminService.getAllUsers());
    }

    @PatchMapping("/users/{userId}/status")
    public ResponseEntity<AdminUserResponse> updateUserStatus(
            @PathVariable UUID userId,
            @Valid @RequestBody Map<String, Boolean> request,
            Principal principal) {

        Boolean enabled = request.get("enabled");

        if (enabled == null) {
            throw new IllegalArgumentException(
                    "The enabled field is required.");
        }

        AdminUserResponse response = adminService.updateUserStatus(
                userId,
                enabled,
                principal.getName());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/verifications")
    public ResponseEntity<List<AdminVerificationResponse>> getAllVerifications() {
        return ResponseEntity.ok(adminService.getAllVerifications());
    }

    @PatchMapping("/verifications/{type}/{id}")
    public ResponseEntity<AdminVerificationResponse> updateVerification(
            @PathVariable String type,
            @PathVariable UUID id,
            @Valid @RequestBody AdminVerificationRequest request,
            Principal principal) {

        AdminVerificationResponse response = adminService.updateVerification(
                type.toUpperCase(),
                id,
                request.getStatus().toUpperCase(),
                request.getRemarks(),
                principal.getName());

        return ResponseEntity.ok(response);
    }
}
