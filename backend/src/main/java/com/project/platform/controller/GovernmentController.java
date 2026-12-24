package com.project.platform.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.project.platform.dto.GovernmentDepartmentRequest;
import com.project.platform.dto.GovernmentDepartmentResponse;
import com.project.platform.dto.GovernmentProblemRequest;
import com.project.platform.dto.GovernmentProblemResponse;
import com.project.platform.dto.StartupDocumentResponse;
import com.project.platform.entity.GovernmentDepartment;
import com.project.platform.entity.GovernmentProblem;
import com.project.platform.entity.GovernmentDocument;
import com.project.platform.entity.User;
import com.project.platform.mapper.EntityMapper;
import com.project.platform.service.GovernmentDepartmentService;
import com.project.platform.service.GovernmentProblemService;
import com.project.platform.service.GovernmentDocumentService;
import com.project.platform.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/government")
@PreAuthorize("hasRole('GOVERNMENT')")
public class GovernmentController {

    private final UserService userService;
    private final GovernmentDepartmentService departmentService;
    private final GovernmentProblemService problemService;
    private final GovernmentDocumentService documentService;
    private final EntityMapper mapper;

    public GovernmentController(
            UserService userService,
            GovernmentDepartmentService departmentService,
            GovernmentProblemService problemService,
            GovernmentDocumentService documentService,
            EntityMapper mapper) {

        this.userService = userService;
        this.departmentService = departmentService;
        this.problemService = problemService;
        this.documentService = documentService;
        this.mapper = mapper;
    }

    private User getCurrentUser(UserDetails principal) {
        return userService.findByEmail(principal.getUsername())
                .orElseThrow(() ->
                        new IllegalArgumentException("User account not found."));
    }

    private GovernmentDepartment getCurrentDepartment(User user) {
        return departmentService.findByUserId(user.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Create your department profile first."));
    }

    // Create department profile
    @PostMapping("/department")
    public ResponseEntity<GovernmentDepartmentResponse> createDepartment(
            @AuthenticationPrincipal UserDetails principal,
            @Valid @RequestBody GovernmentDepartmentRequest request) {

        User user = getCurrentUser(principal);

        if (departmentService.existsByUserId(user.getId())) {
            throw new IllegalArgumentException(
                    "Department profile already exists.");
        }

        GovernmentDepartment department = new GovernmentDepartment();
        department.setUser(user);
        department.setName(request.getName());
        department.setMinistry(request.getMinistry());
        department.setLevel(request.getLevel());
        department.setState(request.getState());
        department.setContactEmail(request.getContactEmail());
        department.setContactPhone(request.getContactPhone());
        department.setDescription(request.getDescription());

        GovernmentDepartment saved =
                departmentService.save(department);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(mapper.toDepartmentResponse(saved));
    }

    // View own department profile
    @GetMapping("/department/me")
    public ResponseEntity<GovernmentDepartmentResponse> getMyDepartment(
            @AuthenticationPrincipal UserDetails principal) {

        User user = getCurrentUser(principal);
        GovernmentDepartment department = getCurrentDepartment(user);

        return ResponseEntity.ok(
                mapper.toDepartmentResponse(department));
    }

    // Publish a government problem
    @PostMapping("/problems")
    public ResponseEntity<GovernmentProblemResponse> createProblem(
            @AuthenticationPrincipal UserDetails principal,
            @Valid @RequestBody GovernmentProblemRequest request) {

        User user = getCurrentUser(principal);
        GovernmentDepartment department = getCurrentDepartment(user);

        GovernmentProblem problem = new GovernmentProblem();
        problem.setDepartment(department);
        problem.setTitle(request.getTitle());
        problem.setDescription(request.getDescription());
        problem.setDomain(request.getDomain());
        problem.setBudgetMin(request.getBudgetMin());
        problem.setBudgetMax(request.getBudgetMax());
        problem.setDeadline(request.getDeadline());
        problem.setStatus("OPEN");

        GovernmentProblem saved = problemService.save(problem);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(mapper.toProblemResponse(saved));
    }

    // View problems belonging to own department
    @GetMapping("/problems/mine")
    public ResponseEntity<List<GovernmentProblemResponse>> getMyProblems(
            @AuthenticationPrincipal UserDetails principal) {

        User user = getCurrentUser(principal);
        GovernmentDepartment department = getCurrentDepartment(user);

        List<GovernmentProblemResponse> responses =
                problemService.findByDepartment(department.getId())
                        .stream()
                        .map(mapper::toProblemResponse)
                        .toList();

        return ResponseEntity.ok(responses);
    }

    // Upload a private government document
    @PostMapping("/documents")
    public ResponseEntity<StartupDocumentResponse> uploadDocument(
            @AuthenticationPrincipal UserDetails principal,
            @RequestParam("documentType") String documentType,
            @RequestParam("file") MultipartFile file) {

        User user = getCurrentUser(principal);
        GovernmentDepartment department = getCurrentDepartment(user);

        GovernmentDocument saved =
                documentService.upload(department, documentType, file);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(toDocumentResponse(saved));
    }

    // View documents belonging to the authenticated department
    @GetMapping("/documents")
    public ResponseEntity<List<StartupDocumentResponse>> getDocuments(
            @AuthenticationPrincipal UserDetails principal) {

        User user = getCurrentUser(principal);
        GovernmentDepartment department = getCurrentDepartment(user);

        List<StartupDocumentResponse> documents =
                documentService.findByDepartmentId(department.getId())
                        .stream()
                        .map(this::toDocumentResponse)
                        .toList();

        return ResponseEntity.ok(documents);
    }

    private StartupDocumentResponse toDocumentResponse(
            GovernmentDocument document) {

        return new StartupDocumentResponse(
                document.getId(),
                document.getDocumentType(),
                document.getFileName(),
                document.getContentType(),
                document.getFileSize(),
                document.getVerificationStatus(),
                document.getVerificationRemarks()
        );
    }}