package com.project.platform.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import com.project.platform.entity.Startup;
import com.project.platform.entity.StartupDocument;
import com.project.platform.entity.User;
import com.project.platform.repository.GovernmentDocumentRepository;
import com.project.platform.repository.GovernmentProblemRepository;
import com.project.platform.repository.ProposalRepository;
import com.project.platform.repository.PilotProjectRepository;
import com.project.platform.repository.PilotMilestoneRepository;
import com.project.platform.repository.PilotKpiRepository;
import com.project.platform.repository.PilotKpiMeasurementRepository;
import com.project.platform.repository.StartupDocumentRepository;
import com.project.platform.repository.UserRoleRepository;

class AdminServiceTest {

    private UserService userService;
    private UserRoleRepository userRoleRepository;
    private GovernmentDepartmentService departmentService;
    private StartupService startupService;
    private GovernmentProblemService problemService;
    private GovernmentDocumentRepository governmentDocumentRepository;
    private GovernmentProblemRepository governmentProblemRepository;
    private StartupDocumentRepository startupDocumentRepository;
    private DocumentStorageService documentStorageService;
    private ProposalRepository proposalRepository;
    private PilotProjectRepository pilotProjectRepository;
    private PilotMilestoneRepository pilotMilestoneRepository;
    private PilotKpiRepository pilotKpiRepository;
    private PilotKpiMeasurementRepository pilotKpiMeasurementRepository;
    private AuditLogService auditLogService;
    private NotificationService notificationService;

    private AdminService adminService;

    private final String adminEmail = "admin.test@example.com";

    private Startup startup;
    private User admin;

    @BeforeEach
    void setUp() {
        userService = mock(UserService.class);
        userRoleRepository = mock(UserRoleRepository.class);
        departmentService = mock(GovernmentDepartmentService.class);
        startupService = mock(StartupService.class);
        problemService = mock(GovernmentProblemService.class);
        governmentDocumentRepository = mock(GovernmentDocumentRepository.class);
        governmentProblemRepository = mock(GovernmentProblemRepository.class);
        startupDocumentRepository = mock(StartupDocumentRepository.class);
        documentStorageService = mock(DocumentStorageService.class);
        proposalRepository = mock(ProposalRepository.class);
        pilotProjectRepository = mock(PilotProjectRepository.class);
        pilotMilestoneRepository = mock(PilotMilestoneRepository.class);
        pilotKpiRepository = mock(PilotKpiRepository.class);
        pilotKpiMeasurementRepository = mock(PilotKpiMeasurementRepository.class);
        auditLogService = mock(AuditLogService.class);
        notificationService = mock(NotificationService.class);

        adminService = new AdminService(
                userService,
                userRoleRepository,
                departmentService,
                startupService,
                problemService,
                governmentDocumentRepository,
                startupDocumentRepository,
                documentStorageService,
                governmentProblemRepository,
                proposalRepository,
                pilotProjectRepository,
                pilotMilestoneRepository,
                pilotKpiRepository,
                pilotKpiMeasurementRepository,
                auditLogService,
                notificationService
        );

        admin = new User();
        ReflectionTestUtils.setField(admin, "id", UUID.randomUUID());
        admin.setFullName("Test Admin");
        admin.setEmail(adminEmail);

        startup = new Startup();
        ReflectionTestUtils.setField(startup, "id", UUID.randomUUID());
        startup.setUser(createStartupOwner());
        startup.setName("Test Startup");
        startup.setRegistrationNumber("TEST-STARTUP-001");
        startup.setSector("Artificial Intelligence");
        startup.setDescription("Test startup description.");
        startup.setVerificationStatus("PENDING");

        when(userService.findByEmail(adminEmail))
                .thenReturn(Optional.of(admin));
    }

    @Test
    void shouldBlockStartupApprovalWhenRequiredDocumentsAreMissing() {

        when(startupDocumentRepository.findByStartupId(startup.getId()))
                .thenReturn(List.of());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> adminService.updateVerification(
                        "STARTUP",
                        startup.getId(),
                        "VERIFIED",
                        "Approved",
                        adminEmail
                )
        );

        assertTrue(exception.getMessage().contains(
                "REGISTRATION_CERTIFICATE"));
        assertTrue(exception.getMessage().contains("COMPANY_PAN"));

        verify(startupService, never()).save(any(Startup.class));
    }

    @Test
    void shouldAllowStartupApprovalWhenAllRequiredDocumentsAreVerified() {

        when(startupDocumentRepository.findByStartupId(startup.getId()))
                .thenReturn(createVerifiedDocuments());

        when(startupService.findById(startup.getId()))
                .thenReturn(Optional.of(startup));

        when(startupService.save(any(Startup.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var response = adminService.updateVerification(
                "STARTUP",
                startup.getId(),
                "VERIFIED",
                "All documents verified.",
                adminEmail
        );

        assertEquals("VERIFIED", startup.getVerificationStatus());
        assertEquals("VERIFIED", response.getVerificationStatus());
        assertNotNull(startup.getVerifiedAt());
        assertEquals(admin.getId(), startup.getVerifiedBy());

        verify(startupService).save(startup);
    }

    @Test
    void shouldResetStartupWhenMandatoryDocumentBecomesPending() {

        startup.setVerificationStatus("VERIFIED");
        startup.setVerifiedAt(java.time.Instant.now());
        startup.setVerifiedBy(admin.getId());

        StartupDocument document = new StartupDocument();
        document.setStartup(startup);
        document.setDocumentType("COMPANY_PAN");
        document.setFileName("company-pan.pdf");
        document.setVerificationStatus("VERIFIED");

        when(startupDocumentRepository.findById(any(UUID.class)))
                .thenReturn(Optional.of(document));

        when(startupDocumentRepository.save(any(StartupDocument.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(startupService.save(any(Startup.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var response = adminService.reviewDocument(
                "STARTUP",
                UUID.randomUUID(),
                "PENDING",
                null,
                adminEmail
        );

        assertEquals("PENDING", document.getVerificationStatus());
        assertEquals("PENDING", startup.getVerificationStatus());
        assertNull(startup.getVerifiedAt());
        assertNull(startup.getVerifiedBy());

        assertEquals("PENDING", response.verificationStatus());

        verify(startupDocumentRepository).save(document);
        verify(startupService).save(startup);
    }

    private List<StartupDocument> createVerifiedDocuments() {
        return List.of(
                createDocument("REGISTRATION_CERTIFICATE"),
                createDocument("COMPANY_PAN"),
                createDocument("AUTHORIZED_REPRESENTATIVE"),
                createDocument("DIRECTOR_DETAILS"),
                createDocument("COMPANY_PROFILE")
        );
    }

    private StartupDocument createDocument(String type) {
        StartupDocument document = new StartupDocument();
        document.setStartup(startup);
        document.setDocumentType(type);
        document.setFileName(type.toLowerCase() + ".pdf");
        document.setVerificationStatus("VERIFIED");
        return document;
    }

    private User createStartupOwner() {
        User owner = new User();
        ReflectionTestUtils.setField(owner, "id", UUID.randomUUID());
        owner.setFullName("Test Founder");
        owner.setEmail("founder.test@example.com");
        return owner;
    }
}