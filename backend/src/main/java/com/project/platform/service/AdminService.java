package com.project.platform.service;

import java.time.Instant;
import com.project.platform.repository.GovernmentProblemRepository;
import com.project.platform.entity.PilotProject;
import com.project.platform.entity.Proposal;
import com.project.platform.entity.GovernmentProblem;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.project.platform.dto.AdminDashboardResponse;
import com.project.platform.dto.AdminDocumentResponse;
import com.project.platform.dto.AdminUserResponse;
import com.project.platform.dto.AdminVerificationResponse;
import com.project.platform.entity.GovernmentDepartment;
import com.project.platform.entity.GovernmentDocument;
import com.project.platform.entity.StartupDocument;
import com.project.platform.entity.Startup;
import com.project.platform.entity.User;
import com.project.platform.repository.UserRoleRepository;
import com.project.platform.repository.GovernmentDocumentRepository;
import com.project.platform.repository.StartupDocumentRepository;
import com.project.platform.repository.ProposalRepository;
import com.project.platform.repository.PilotProjectRepository;
import com.project.platform.repository.PilotMilestoneRepository;
import com.project.platform.repository.PilotKpiRepository;
import com.project.platform.repository.PilotKpiMeasurementRepository;

@Service
@Transactional(readOnly = true)
public class AdminService {

    private final UserService userService;
    private final UserRoleRepository userRoleRepository;
    private final GovernmentDepartmentService departmentService;
    private final StartupService startupService;
    private final GovernmentProblemService problemService;
    private final GovernmentDocumentRepository governmentDocumentRepository;
    private final StartupDocumentRepository startupDocumentRepository;
    private final DocumentStorageService documentStorageService;
    private final GovernmentProblemRepository governmentProblemRepository;
    private final ProposalRepository proposalRepository;
    private final PilotProjectRepository pilotProjectRepository;
    private final PilotMilestoneRepository pilotMilestoneRepository;
    private final PilotKpiRepository pilotKpiRepository;
    private final PilotKpiMeasurementRepository pilotKpiMeasurementRepository;
    private final AuditLogService auditLogService;
    private final NotificationService notificationService;

    public AdminService(
            UserService userService,
            UserRoleRepository userRoleRepository,
            GovernmentDepartmentService departmentService,
            StartupService startupService,
            GovernmentProblemService problemService,
            GovernmentDocumentRepository governmentDocumentRepository,
            StartupDocumentRepository startupDocumentRepository,
            DocumentStorageService documentStorageService,
            GovernmentProblemRepository governmentProblemRepository,
            ProposalRepository proposalRepository,
            PilotProjectRepository pilotProjectRepository,
            PilotMilestoneRepository pilotMilestoneRepository,
            PilotKpiRepository pilotKpiRepository,
            PilotKpiMeasurementRepository pilotKpiMeasurementRepository,
            AuditLogService auditLogService,
            NotificationService notificationService) {
        this.userService = userService;
        this.userRoleRepository = userRoleRepository;
        this.departmentService = departmentService;
        this.startupService = startupService;
        this.problemService = problemService;
        this.governmentDocumentRepository = governmentDocumentRepository;
        this.startupDocumentRepository = startupDocumentRepository;
        this.documentStorageService = documentStorageService;
        this.governmentProblemRepository = governmentProblemRepository;
        this.proposalRepository = proposalRepository;
        this.pilotProjectRepository = pilotProjectRepository;
        this.pilotMilestoneRepository = pilotMilestoneRepository;
        this.pilotKpiRepository = pilotKpiRepository;
        this.pilotKpiMeasurementRepository = pilotKpiMeasurementRepository;
        this.auditLogService = auditLogService;
        this.notificationService = notificationService;
    }

    public AdminDashboardResponse getDashboardStats() {
        long totalUsers = userService.findAll().size();
        long governmentDepartments = departmentService.findAll().size();
        long startups = startupService.findAll().size();

        long pendingVerifications =
                departmentService.countByVerificationStatus("PENDING")
                + startupService.countByVerificationStatus("PENDING");

        long totalProblems = problemService.countAll();
        long totalProposals = proposalRepository.count();
        long totalPilotProjects = pilotProjectRepository.count();

        Map<String, Long> organizationVerificationStats = new TreeMap<>();
        for (String status : List.of("VERIFIED", "PENDING", "REJECTED")) {
            organizationVerificationStats.put(
                    status,
                    departmentService.countByVerificationStatus(status)
                    + startupService.countByVerificationStatus(status));
        }

        Map<String, Long> problemStatusStats =
                countStatuses(governmentProblemRepository.findAll(), GovernmentProblem::getStatus);

        Map<String, Long> proposalStatusStats =
                countStatuses(proposalRepository.findAll(), Proposal::getStatus);

        Map<String, Long> pilotStatusStats =
                countStatuses(pilotProjectRepository.findAll(), PilotProject::getStatus);

        Map<String, Long> milestoneStatusStats =
                countStatuses(pilotMilestoneRepository.findAll(),
                        com.project.platform.entity.PilotMilestone::getStatus);

        Map<String, Long> kpiStats = new TreeMap<>();
        kpiStats.put("ACTIVE", pilotKpiRepository.countByActive(true));
        kpiStats.put("INACTIVE", pilotKpiRepository.countByActive(false));

        countStatuses(pilotKpiMeasurementRepository.findAll(),
                com.project.platform.entity.PilotKpiMeasurement::getStatus)
                .forEach((status, count) ->
                        kpiStats.put("MEASUREMENT_" + status, count));

        return new AdminDashboardResponse(
                totalUsers,
                governmentDepartments,
                startups,
                pendingVerifications,
                totalProblems,
                totalProposals,
                totalPilotProjects,
                organizationVerificationStats,
                problemStatusStats,
                proposalStatusStats,
                pilotStatusStats,
                milestoneStatusStats,
                kpiStats);
    }

    private <T> Map<String, Long> countStatuses(
            List<T> records,
            Function<T, String> statusExtractor) {
        return records.stream()
                .collect(Collectors.groupingBy(
                        record -> {
                            String status = statusExtractor.apply(record);
                            return status == null ? "UNKNOWN" : status;
                        },
                        TreeMap::new,
                        Collectors.counting()));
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

        auditLogService.log(
                userService.findByEmail(currentAdminEmail)
                        .orElseThrow(() -> new IllegalArgumentException("Admin account not found.")),
                enabled ? "USER_ACTIVATED" : "USER_DEACTIVATED",
                "USER",
                user.getId(),
                (enabled ? "Activated" : "Deactivated")
                        + " user account: " + user.getEmail());

        return new AdminUserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                role,
                Boolean.TRUE.equals(user.getEnabled()),
                user.getCreatedAt());
    }


    public List<AdminDocumentResponse> getAllDocuments(
            String type,
            String status) {

        String normalizedType = type == null || type.isBlank()
                ? null
                : type.trim().toUpperCase(java.util.Locale.ROOT);

        String normalizedStatus = status == null || status.isBlank()
                ? null
                : status.trim().toUpperCase(java.util.Locale.ROOT);

        if (normalizedType != null &&
                !List.of("GOVERNMENT", "STARTUP").contains(normalizedType)) {
            throw new IllegalArgumentException("Invalid document owner type.");
        }

        if (normalizedStatus != null &&
                !List.of("PENDING", "VERIFIED", "REJECTED")
                        .contains(normalizedStatus)) {
            throw new IllegalArgumentException("Invalid document verification status.");
        }

        List<AdminDocumentResponse> governmentDocuments =
                "STARTUP".equals(normalizedType)
                        ? List.of()
                        : (normalizedStatus == null
                                ? governmentDocumentRepository.findAll()
                                : governmentDocumentRepository
                                        .findByVerificationStatus(normalizedStatus))
                                .stream()
                                .map(document -> new AdminDocumentResponse(
                                        document.getId(),
                                        "GOVERNMENT",
                                        document.getDepartment().getId(),
                                        document.getDocumentType(),
                                        document.getFileName(),
                                        document.getContentType(),
                                        document.getFileSize(),
                                        document.getVerificationStatus(),
                                        document.getVerificationRemarks(),
                                        document.getDepartment().getUser().getFullName(),
                                        document.getDepartment().getUser().getEmail(),
                                        document.getCreatedAt()))
                                .collect(Collectors.toList());

        List<AdminDocumentResponse> startupDocuments =
                "GOVERNMENT".equals(normalizedType)
                        ? List.of()
                        : (normalizedStatus == null
                                ? startupDocumentRepository.findAll()
                                : startupDocumentRepository
                                        .findByVerificationStatus(normalizedStatus))
                                .stream()
                                .map(document -> new AdminDocumentResponse(
                                        document.getId(),
                                        "STARTUP",
                                        document.getStartup().getId(),
                                        document.getDocumentType(),
                                        document.getFileName(),
                                        document.getContentType(),
                                        document.getFileSize(),
                                        document.getVerificationStatus(),
                                        document.getVerificationRemarks(),
                                        document.getStartup().getUser().getFullName(),
                                        document.getStartup().getUser().getEmail(),
                                        document.getCreatedAt()))
                                .collect(Collectors.toList());

        return Stream.concat(
                governmentDocuments.stream(),
                startupDocuments.stream()
        ).collect(Collectors.toList());
    }

    @Transactional
    public AdminDocumentResponse reviewDocument(
            String type,
            UUID documentId,
            String status,
            String remarks,
            String adminEmail) {

        String normalizedType = type == null
                ? ""
                : type.trim().toUpperCase(java.util.Locale.ROOT);

        String normalizedStatus = status == null
                ? ""
                : status.trim().toUpperCase(java.util.Locale.ROOT);

        if (!List.of("GOVERNMENT", "STARTUP").contains(normalizedType)) {
            throw new IllegalArgumentException("Invalid document owner type.");
        }

        if (!List.of("PENDING", "VERIFIED", "REJECTED")
                .contains(normalizedStatus)) {
            throw new IllegalArgumentException("Invalid document verification status.");
        }

        if ("REJECTED".equals(normalizedStatus) &&
                (remarks == null || remarks.isBlank())) {
            throw new IllegalArgumentException(
                    "Remarks are required when rejecting a document.");
        }

        User admin = userService.findByEmail(adminEmail)
                .orElseThrow(() ->
                        new IllegalArgumentException("Admin account not found."));

        Instant reviewedAt = "PENDING".equals(normalizedStatus)
                ? null
                : Instant.now();

        UUID reviewedBy = "PENDING".equals(normalizedStatus)
                ? null
                : admin.getId();

        if ("GOVERNMENT".equals(normalizedType)) {

            GovernmentDocument document = governmentDocumentRepository
                    .findById(documentId)
                    .orElseThrow(() ->
                            new IllegalArgumentException("Government document not found."));

            document.setVerificationStatus(normalizedStatus);
            document.setVerificationRemarks(remarks);
            document.setVerifiedAt(reviewedAt);
            document.setVerifiedBy(reviewedBy);

            document = governmentDocumentRepository.save(document);

            auditLogService.log(
                    admin,
                    "DOCUMENT_" + normalizedStatus,
                    "GOVERNMENT_DOCUMENT",
                    document.getId(),
                    normalizedStatus + " government document: "
                            + document.getDocumentType());

            notifyDocumentOwner(
                    document.getDepartment().getUser(),
                    normalizedType,
                    document.getDocumentType(),
                    normalizedStatus,
                    remarks,
                    document.getId());

            if ("REJECTED".equals(normalizedStatus) &&
                    List.of(
                            "AUTHORIZATION_LETTER",
                            "DEPARTMENT_PROOF",
                            "OFFICER_ID"
                    ).contains(document.getDocumentType())) {

                GovernmentDepartment department = document.getDepartment();

                department.setVerificationStatus("PENDING");
                department.setVerifiedAt(null);
                department.setVerifiedBy(null);

                departmentService.save(department);
            }

            return new AdminDocumentResponse(
                    document.getId(),
                    "GOVERNMENT",
                    document.getDepartment().getId(),
                    document.getDocumentType(),
                    document.getFileName(),
                    document.getContentType(),
                    document.getFileSize(),
                    document.getVerificationStatus(),
                    document.getVerificationRemarks(),
                    document.getDepartment().getUser().getFullName(),
                    document.getDepartment().getUser().getEmail(),
                    document.getCreatedAt());
        }

        StartupDocument document = startupDocumentRepository
                .findById(documentId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Startup document not found."));

        document.setVerificationStatus(normalizedStatus);
        document.setVerificationRemarks(remarks);
        document.setVerifiedAt(reviewedAt);
        document.setVerifiedBy(reviewedBy);

        document = startupDocumentRepository.save(document);

        auditLogService.log(
                admin,
                "DOCUMENT_" + normalizedStatus,
                "STARTUP_DOCUMENT",
                document.getId(),
                normalizedStatus + " startup document: "
                        + document.getDocumentType());

        notifyDocumentOwner(
                document.getStartup().getUser(),
                normalizedType,
                document.getDocumentType(),
                normalizedStatus,
                remarks,
                document.getId());

        if (!"VERIFIED".equals(normalizedStatus) &&
                List.of(
                        "REGISTRATION_CERTIFICATE",
                        "COMPANY_PAN",
                        "AUTHORIZED_REPRESENTATIVE",
                        "DIRECTOR_DETAILS",
                        "COMPANY_PROFILE"
                ).contains(document.getDocumentType())) {

            Startup startup = document.getStartup();

            startup.setVerificationStatus("PENDING");
            startup.setVerifiedAt(null);
            startup.setVerifiedBy(null);

            startupService.save(startup);
        }

        return new AdminDocumentResponse(
                document.getId(),
                "STARTUP",
                document.getStartup().getId(),
                document.getDocumentType(),
                document.getFileName(),
                document.getContentType(),
                document.getFileSize(),
                document.getVerificationStatus(),
                document.getVerificationRemarks(),
                document.getStartup().getUser().getFullName(),
                document.getStartup().getUser().getEmail(),
                document.getCreatedAt());
    }

    private void notifyOrganizationOwner(
            User owner,
            String ownerType,
            String organizationName,
            String status,
            String remarks,
            UUID organizationId) {

        if (!"VERIFIED".equals(status) && !"REJECTED".equals(status)) {
            return;
        }

        String title = "VERIFIED".equals(status)
                ? "Organization verification approved"
                : "Organization verification rejected";

        String message = "Your " + ownerType.toLowerCase()
                + " profile (" + organizationName + ") has been "
                + ("VERIFIED".equals(status) ? "approved." : "rejected.");

        if ("REJECTED".equals(status) && remarks != null && !remarks.isBlank()) {
            message += " Admin remarks: " + remarks.trim();
        }

        notificationService.createNotification(
                owner.getId(),
                title,
                message,
                "VERIFICATION",
                ownerType + "_PROFILE",
                organizationId);
    }
    private void notifyDocumentOwner(
            User owner,
            String ownerType,
            String documentType,
            String status,
            String remarks,
            UUID documentId) {

        if (!"VERIFIED".equals(status) && !"REJECTED".equals(status)) {
            return;
        }

        String readableDocumentType = documentType.replace("_", " ").toLowerCase();

        String title = "VERIFIED".equals(status)
                ? "Document approved"
                : "Document rejected";

        String message = "Your " + readableDocumentType + " has been "
                + ("VERIFIED".equals(status) ? "approved." : "rejected.");

        if ("REJECTED".equals(status) && remarks != null && !remarks.isBlank()) {
            message += " Admin remarks: " + remarks.trim();
        }

        notificationService.createNotification(
                owner.getId(),
                title,
                message,
                "DOCUMENT",
                ownerType + "_DOCUMENT",
                documentId);
    }
    public AdminStoredFile getDocumentFile(String type, UUID documentId) {

        String normalizedType = type == null
                ? ""
                : type.trim().toUpperCase(java.util.Locale.ROOT);

        String storageKey;
        String fileName;
        String contentType;

        if ("GOVERNMENT".equals(normalizedType)) {
            GovernmentDocument document = governmentDocumentRepository
                    .findById(documentId)
                    .orElseThrow(() ->
                            new IllegalArgumentException("Government document not found."));

            storageKey = document.getStorageKey();
            fileName = document.getFileName();
            contentType = document.getContentType();

        } else if ("STARTUP".equals(normalizedType)) {
            StartupDocument document = startupDocumentRepository
                    .findById(documentId)
                    .orElseThrow(() ->
                            new IllegalArgumentException("Startup document not found."));

            storageKey = document.getStorageKey();
            fileName = document.getFileName();
            contentType = document.getContentType();

        } else {
            throw new IllegalArgumentException("Invalid document owner type.");
        }

        if (storageKey == null || storageKey.isBlank()) {
            throw new IllegalArgumentException(
                    "This document does not have a privately stored file.");
        }

        Path filePath = documentStorageService.resolveStoragePath(storageKey);

        if (!Files.isRegularFile(filePath)) {
            throw new IllegalArgumentException("Stored document file was not found.");
        }

        if (!List.of("application/pdf", "image/jpeg", "image/png")
                .contains(contentType)) {
            throw new IllegalArgumentException("Unsupported stored document content type.");
        }

        return new AdminStoredFile(filePath, fileName, contentType);
    }

    public record AdminStoredFile(
            Path path,
            String fileName,
            String contentType
    ) {}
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

    private void validateRequiredDocuments(String type, UUID profileId) {

        List<String> requiredTypes;

        if ("GOVERNMENT".equals(type)) {
            requiredTypes = List.of(
                    "AUTHORIZATION_LETTER",
                    "DEPARTMENT_PROOF",
                    "OFFICER_ID"
            );

            List<GovernmentDocument> documents =
                    governmentDocumentRepository.findByDepartmentId(profileId);

            validateDocumentStatuses(requiredTypes, documents.stream()
                    .collect(java.util.stream.Collectors.toMap(
                            GovernmentDocument::getDocumentType,
                            GovernmentDocument::getVerificationStatus,
                            (first, second) -> first
                    )));

        } else {
            requiredTypes = List.of(
                    "REGISTRATION_CERTIFICATE",
                    "COMPANY_PAN",
                    "AUTHORIZED_REPRESENTATIVE",
                    "DIRECTOR_DETAILS",
                    "COMPANY_PROFILE"
            );

            List<StartupDocument> documents =
                    startupDocumentRepository.findByStartupId(profileId);

            validateDocumentStatuses(requiredTypes, documents.stream()
                    .collect(java.util.stream.Collectors.toMap(
                            StartupDocument::getDocumentType,
                            StartupDocument::getVerificationStatus,
                            (first, second) -> first
                    )));
        }
    }

    private void validateDocumentStatuses(
            List<String> requiredTypes,
            Map<String, String> documentStatuses) {

        List<String> incompleteDocuments = requiredTypes.stream()
                .filter(documentType ->
                        !"VERIFIED".equals(documentStatuses.get(documentType)))
                .toList();

        if (!incompleteDocuments.isEmpty()) {
            throw new IllegalArgumentException(
                    "Profile cannot be verified. These required documents "
                            + "are missing or not yet verified: "
                            + String.join(", ", incompleteDocuments)
            );
        }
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

        if ("VERIFIED".equals(status)) {
            validateRequiredDocuments(type, profileId);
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

            auditLogService.log(
                    admin,
                    "ORGANIZATION_" + status,
                    "GOVERNMENT_DEPARTMENT",
                    department.getId(),
                    status + " government department: " + department.getName());

            notifyOrganizationOwner(
                    department.getUser(),
                    "GOVERNMENT",
                    department.getName(),
                    status,
                    remarks,
                    department.getId());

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

        auditLogService.log(
                admin,
                "ORGANIZATION_" + status,
                "STARTUP",
                startup.getId(),
                status + " startup profile: " + startup.getName());

        notifyOrganizationOwner(
                startup.getUser(),
                "STARTUP",
                startup.getName(),
                status,
                remarks,
                startup.getId());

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

    // Read-only Admin platform monitoring views

    public List<AdminProblemResponse> getAllProblems() {
        return governmentProblemRepository.findAll().stream()
                .map(problem -> new AdminProblemResponse(
                        problem.getId(),
                        problem.getTitle(),
                        problem.getDescription(),
                        problem.getDomain(),
                        problem.getBudgetMin(),
                        problem.getBudgetMax(),
                        problem.getDeadline(),
                        problem.getStatus(),
                        problem.getDepartment() != null
                                ? problem.getDepartment().getName() : null,
                        problem.getCreatedAt()))
                .toList();
    }

    public List<AdminProposalResponse> getAllProposals() {
        return proposalRepository.findAll().stream()
                .map(proposal -> {
                    var matchingResult = proposal.getInvitation().getMatchingResult();
                    var problem = matchingResult.getProblem();
                    var startup = matchingResult.getStartup();

                    return new AdminProposalResponse(
                            proposal.getId(),
                            proposal.getTitle(),
                            problem.getTitle(),
                            startup.getName(),
                            proposal.getRequestedBudget(),
                            proposal.getEstimatedTimelineWeeks(),
                            proposal.getStatus(),
                            proposal.getSubmittedAt(),
                            proposal.getReviewedAt());
                })
                .toList();
    }

    public List<AdminPilotResponse> getAllPilotProjects() {
        return pilotProjectRepository.findAll().stream()
                .map(pilot -> {
                    Proposal proposal = pilot.getProposal();
                    var matchingResult = proposal.getInvitation().getMatchingResult();

                    return new AdminPilotResponse(
                            pilot.getId(),
                            proposal.getTitle(),
                            matchingResult.getProblem().getTitle(),
                            matchingResult.getStartup().getName(),
                            pilot.getApprovedBudget(),
                            pilot.getStartDate(),
                            pilot.getExpectedEndDate(),
                            pilot.getActualEndDate(),
                            pilot.getStatus(),
                            pilot.getCreatedAt());
                })
                .toList();
    }

    public record AdminProblemResponse(
            UUID id,
            String title,
            String description,
            String domain,
            BigDecimal budgetMin,
            BigDecimal budgetMax,
            LocalDate deadline,
            String status,
            String departmentName,
            Instant createdAt) {}

    public record AdminProposalResponse(
            UUID id,
            String title,
            String problemTitle,
            String startupName,
            BigDecimal requestedBudget,
            Integer estimatedTimelineWeeks,
            String status,
            Instant submittedAt,
            Instant reviewedAt) {}

    public record AdminPilotResponse(
            UUID id,
            String proposalTitle,
            String problemTitle,
            String startupName,
            BigDecimal approvedBudget,
            LocalDate startDate,
            LocalDate expectedEndDate,
            LocalDate actualEndDate,
            String status,
            Instant createdAt) {}
}
