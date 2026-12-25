package com.project.platform.controller;

import java.security.Principal;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.project.platform.dto.AdminDashboardResponse;
import com.project.platform.dto.AdminDocumentResponse;
import com.project.platform.dto.AdminDocumentReviewRequest;
import com.project.platform.dto.AdminUserResponse;
import com.project.platform.dto.AdminVerificationRequest;
import com.project.platform.dto.AdminVerificationResponse;
import com.project.platform.service.AdminService;
import com.project.platform.semantic.service.SemanticEmbeddingBackfillService;
import com.project.platform.semantic.dto.SemanticBackfillResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;
    private final SemanticEmbeddingBackfillService semanticBackfillService;

    public AdminController(
            AdminService adminService,
            SemanticEmbeddingBackfillService semanticBackfillService) {
        this.adminService = adminService;
        this.semanticBackfillService = semanticBackfillService;
    }


    @org.springframework.web.bind.annotation.PostMapping("/semantic/backfill")
    public ResponseEntity<SemanticBackfillResponse> backfillSemanticEmbeddings() {
        int processed = semanticBackfillService.backfillAll();

        return ResponseEntity.ok(new SemanticBackfillResponse(
                processed,
                "Semantic embeddings backfilled successfully."
        ));
    }
    @GetMapping("/semantic/backfill/status")
    public ResponseEntity<Map<String, Boolean>> getSemanticBackfillStatus() {
        return ResponseEntity.ok(
                Map.of("running", semanticBackfillService.isRunning()));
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


    @GetMapping("/documents")
    public ResponseEntity<List<AdminDocumentResponse>> getAllDocuments(
            @org.springframework.web.bind.annotation.RequestParam(required = false) String type,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String status) {

        return ResponseEntity.ok(adminService.getAllDocuments(type, status));
    }

    @GetMapping("/documents/{type}/{id}/file")
    public ResponseEntity<Resource> getDocumentFile(
            @PathVariable String type,
            @PathVariable UUID id,
            @RequestParam(defaultValue = "false") boolean download) {

        AdminService.AdminStoredFile storedFile =
                adminService.getDocumentFile(type, id);

        Resource resource = new FileSystemResource(storedFile.path());

        ContentDisposition disposition = (download
                ? ContentDisposition.attachment()
                : ContentDisposition.inline())
                .filename(storedFile.fileName(), StandardCharsets.UTF_8)
                .build();

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(storedFile.contentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .header("X-Content-Type-Options", "nosniff")
                .body(resource);
    }
    @GetMapping("/verifications")
    public ResponseEntity<List<AdminVerificationResponse>> getAllVerifications() {
        return ResponseEntity.ok(adminService.getAllVerifications());
    }


    @PatchMapping("/documents/{type}/{id}")
    public ResponseEntity<AdminDocumentResponse> reviewDocument(
            @PathVariable String type,
            @PathVariable UUID id,
            @Valid @RequestBody AdminDocumentReviewRequest request,
            Principal principal) {

        AdminDocumentResponse response = adminService.reviewDocument(
                type,
                id,
                request.getStatus(),
                request.getRemarks(),
                principal.getName());

        return ResponseEntity.ok(response);
    }
    @PatchMapping("/verifications/{type}/{id}")
    public ResponseEntity<AdminVerificationResponse> updateVerification(
            @PathVariable String type,
            @PathVariable UUID id,
            @Valid @RequestBody AdminVerificationRequest request,
            Principal principal) {

        AdminVerificationResponse response = adminService.updateVerification(
                type.toUpperCase(Locale.ROOT),
                id,
                request.getStatus().toUpperCase(Locale.ROOT),
                request.getRemarks(),
                principal.getName());

        return ResponseEntity.ok(response);
    }
}
