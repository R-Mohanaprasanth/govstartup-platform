package com.project.platform.controller;

import java.security.Principal;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.time.Instant;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.project.platform.dto.AdminDashboardResponse;
import com.project.platform.dto.AdminDocumentResponse;
import com.project.platform.dto.AdminDocumentReviewRequest;
import com.project.platform.dto.AdminUserResponse;
import com.project.platform.dto.AdminAuditLogResponse;
import org.springframework.data.domain.Page;
import com.project.platform.dto.AdminVerificationRequest;
import com.project.platform.dto.AdminVerificationResponse;
import com.project.platform.service.AdminService;
import com.project.platform.service.AuditLogService;
import com.project.platform.service.AdminDocumentAiAnalysisService;
import com.project.platform.semantic.service.SemanticEmbeddingBackfillService;
import com.project.platform.semantic.dto.SemanticBackfillResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;
    private final SemanticEmbeddingBackfillService semanticBackfillService;
    private final AdminDocumentAiAnalysisService documentAiAnalysisService;
    private final AuditLogService auditLogService;

    public AdminController(
            AdminService adminService,
            SemanticEmbeddingBackfillService semanticBackfillService,
            AdminDocumentAiAnalysisService documentAiAnalysisService,
            AuditLogService auditLogService) {
        this.adminService = adminService;
        this.semanticBackfillService = semanticBackfillService;
        this.documentAiAnalysisService = documentAiAnalysisService;
        this.auditLogService = auditLogService;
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

    @PostMapping("/documents/{type}/{id}/ai-analysis")
    public ResponseEntity<AdminDocumentAiAnalysisService.AnalysisRecord>
            analyzeDocumentWithAi(
                    @PathVariable String type,
                    @PathVariable UUID id) {

        return ResponseEntity.ok(
                documentAiAnalysisService.analyze(type, id));
    }

    @GetMapping("/documents/{type}/{id}/ai-analysis")
    public ResponseEntity<List<AdminDocumentAiAnalysisService.AnalysisRecord>>
            getDocumentAiAnalysisHistory(
                    @PathVariable String type,
                    @PathVariable UUID id) {

        return ResponseEntity.ok(
                documentAiAnalysisService.getHistory(type, id));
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

    @GetMapping("/problems")
    public ResponseEntity<List<AdminService.AdminProblemResponse>> getAllProblems() {
        return ResponseEntity.ok(adminService.getAllProblems());
    }

    @GetMapping("/proposals")
    public ResponseEntity<List<AdminService.AdminProposalResponse>> getAllProposals() {
        return ResponseEntity.ok(adminService.getAllProposals());
    }

    @GetMapping("/pilots")
    public ResponseEntity<List<AdminService.AdminPilotResponse>> getAllPilotProjects() {
        return ResponseEntity.ok(adminService.getAllPilotProjects());
    }
    @GetMapping("/audit-logs")
    public ResponseEntity<Map<String, Object>> getAuditLogs(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String actionType,
            @RequestParam(required = false) String entityType,
            @RequestParam(required = false) Instant from,
            @RequestParam(required = false) Instant to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Page<com.project.platform.entity.AuditLog> result =
                auditLogService.search(
                        search, actionType, entityType, from, to, page, size);

        List<AdminAuditLogResponse> records = result.getContent().stream()
                .map(item -> new AdminAuditLogResponse(
                        item.getId(),
                        item.getActorUserId(),
                        item.getActorName(),
                        item.getActorEmail(),
                        item.getActionType(),
                        item.getEntityType(),
                        item.getEntityId(),
                        item.getDescription(),
                        item.getCreatedAt()))
                .toList();

        return ResponseEntity.ok(Map.of(
                "content", records,
                "page", result.getNumber(),
                "size", result.getSize(),
                "totalElements", result.getTotalElements(),
                "totalPages", result.getTotalPages(),
                "first", result.isFirst(),
                "last", result.isLast()));
    }
}
