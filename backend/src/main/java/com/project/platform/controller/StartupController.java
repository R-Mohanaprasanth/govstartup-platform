package com.project.platform.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.project.platform.dto.StartupDocumentResponse;
import com.project.platform.dto.StartupProductRequest;
import com.project.platform.dto.StartupProductResponse;
import com.project.platform.dto.StartupRequest;
import com.project.platform.dto.StartupResponse;
import com.project.platform.dto.StartupTechnologyRequest;
import com.project.platform.dto.StartupTechnologyResponse;
import com.project.platform.entity.Startup;
import com.project.platform.entity.StartupDocument;
import com.project.platform.entity.StartupProduct;
import com.project.platform.entity.StartupTechnology;
import com.project.platform.entity.User;
import com.project.platform.mapper.EntityMapper;
import com.project.platform.service.StartupDocumentService;
import com.project.platform.service.StartupProductService;
import com.project.platform.service.StartupService;
import com.project.platform.service.AuditLogService;
import com.project.platform.service.StartupTechnologyService;
import com.project.platform.service.UserService;
import com.project.platform.exception.DuplicateResourceException;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/startup")
@PreAuthorize("hasRole('STARTUP')")
public class StartupController {

    private final UserService userService;
    private final StartupService startupService;
    private final StartupProductService productService;
    private final StartupTechnologyService technologyService;
    private final StartupDocumentService documentService;
    private final EntityMapper mapper;
    private final AuditLogService auditLogService;

    public StartupController(
            UserService userService,
            StartupService startupService,
            StartupProductService productService,
            StartupTechnologyService technologyService,
            StartupDocumentService documentService,
            EntityMapper mapper,
            AuditLogService auditLogService) {

        this.userService = userService;
        this.startupService = startupService;
        this.productService = productService;
        this.technologyService = technologyService;
        this.documentService = documentService;
        this.mapper = mapper;
        this.auditLogService = auditLogService;
    }

    private User getCurrentUser(UserDetails principal) {
        return userService.findByEmail(principal.getUsername())
                .orElseThrow(() ->
                        new IllegalArgumentException("User account not found."));
    }

    private Startup getCurrentStartup(User user) {
        return startupService.findByUserId(user.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Create your startup profile first."));
    }

    // Create startup profile
    @PostMapping("/profile")
    public ResponseEntity<StartupResponse> createProfile(
            @AuthenticationPrincipal UserDetails principal,
            @Valid @RequestBody StartupRequest request) {

        User user = getCurrentUser(principal);

        if (startupService.existsByUserId(user.getId())) {
    throw new DuplicateResourceException(
            "Startup profile already exists.");
}

        Startup startup = new Startup();
        startup.setUser(user);
        startup.setName(request.getName());
        startup.setRegistrationNumber(request.getRegistrationNumber());
        startup.setDpiitNumber(request.getDpiitNumber());
        startup.setSector(request.getSector());
        startup.setFoundedYear(request.getFoundedYear());
        startup.setTeamSize(request.getTeamSize());
        startup.setCity(request.getCity());
        startup.setState(request.getState());
        startup.setWebsite(request.getWebsite());
        startup.setDescription(request.getDescription());

        Startup saved = startupService.save(startup);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(mapper.toStartupResponse(saved));
    }

    // View own startup profile
    @GetMapping("/profile/me")
    public ResponseEntity<StartupResponse> getMyProfile(
            @AuthenticationPrincipal UserDetails principal) {

        User user = getCurrentUser(principal);
        Startup startup = getCurrentStartup(user);

        return ResponseEntity.ok(mapper.toStartupResponse(startup));
    }

    // Update own startup profile
    @PutMapping("/profile")
    public ResponseEntity<StartupResponse> updateProfile(
            @AuthenticationPrincipal UserDetails principal,
            @Valid @RequestBody StartupRequest request) {

        User user = getCurrentUser(principal);
        Startup startup = getCurrentStartup(user);

        if (startupService.registrationNumberExistsForAnother(
                request.getRegistrationNumber(), startup.getId())) {
            throw new DuplicateResourceException(
                    "Another startup already uses this registration number.");
        }

        if (startupService.dpiitNumberExistsForAnother(
                request.getDpiitNumber(), startup.getId())) {
            throw new DuplicateResourceException(
                    "Another startup already uses this DPIIT number.");
        }

        startup.setName(request.getName());
        startup.setRegistrationNumber(request.getRegistrationNumber());
        startup.setDpiitNumber(request.getDpiitNumber());
        startup.setSector(request.getSector());
        startup.setFoundedYear(request.getFoundedYear());
        startup.setTeamSize(request.getTeamSize());
        startup.setCity(request.getCity());
        startup.setState(request.getState());
        startup.setWebsite(request.getWebsite());
        startup.setDescription(request.getDescription());

        Startup saved = startupService.save(startup);

        auditLogService.log(
                user,
                "STARTUP_PROFILE_UPDATED",
                "STARTUP",
                saved.getId(),
                "Updated startup profile: " + saved.getName());

        return ResponseEntity.ok(mapper.toStartupResponse(saved));
    }

    // Add a product
    @PostMapping("/products")
    public ResponseEntity<StartupProductResponse> addProduct(
            @AuthenticationPrincipal UserDetails principal,
            @Valid @RequestBody StartupProductRequest request) {

        User user = getCurrentUser(principal);
        Startup startup = getCurrentStartup(user);

        StartupProduct product = new StartupProduct();
        product.setStartup(startup);
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setStage(request.getStage());

        StartupProduct saved = productService.save(product);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(mapper.toProductResponse(saved));
    }

    // View own products
    @GetMapping("/products")
    public ResponseEntity<List<StartupProductResponse>> getProducts(
            @AuthenticationPrincipal UserDetails principal) {

        User user = getCurrentUser(principal);
        Startup startup = getCurrentStartup(user);

        List<StartupProductResponse> products =
                productService.findByStartupId(startup.getId())
                        .stream()
                        .map(mapper::toProductResponse)
                        .toList();

        return ResponseEntity.ok(products);
    }

    // Add a technology
    @PostMapping("/technologies")
    public ResponseEntity<StartupTechnologyResponse> addTechnology(
            @AuthenticationPrincipal UserDetails principal,
            @Valid @RequestBody StartupTechnologyRequest request) {

        User user = getCurrentUser(principal);
        Startup startup = getCurrentStartup(user);

        StartupTechnology technology = new StartupTechnology();
        technology.setStartup(startup);
        technology.setTechnologyName(request.getTechnologyName());

        StartupTechnology saved = technologyService.save(technology);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new StartupTechnologyResponse(
                        saved.getId(),
                        saved.getTechnologyName()
                ));
    }

    // View own technologies
    @GetMapping("/technologies")
    public ResponseEntity<List<StartupTechnologyResponse>> getTechnologies(
            @AuthenticationPrincipal UserDetails principal) {

        User user = getCurrentUser(principal);
        Startup startup = getCurrentStartup(user);

        List<StartupTechnologyResponse> technologies =
                technologyService.findByStartupId(startup.getId())
                        .stream()
                        .map(item -> new StartupTechnologyResponse(
                                item.getId(),
                                item.getTechnologyName()
                        ))
                        .toList();

        return ResponseEntity.ok(technologies);
    }

    // Upload a private startup document
    @PostMapping("/documents")
    public ResponseEntity<StartupDocumentResponse> addDocument(
            @AuthenticationPrincipal UserDetails principal,
            @RequestParam("documentType") String documentType,
            @RequestParam("file") MultipartFile file) {

        User user = getCurrentUser(principal);
        Startup startup = getCurrentStartup(user);

        StartupDocument saved =
                documentService.upload(startup, documentType, file);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(toDocumentResponse(saved));
    }

    // View own document metadata and verification status
    @GetMapping("/documents")
    public ResponseEntity<List<StartupDocumentResponse>> getDocuments(
            @AuthenticationPrincipal UserDetails principal) {

        User user = getCurrentUser(principal);
        Startup startup = getCurrentStartup(user);

        List<StartupDocumentResponse> documents =
                documentService.findByStartupId(startup.getId())
                        .stream()
                        .map(this::toDocumentResponse)
                        .toList();

        return ResponseEntity.ok(documents);
    }

    private StartupDocumentResponse toDocumentResponse(
            StartupDocument document) {

        return new StartupDocumentResponse(
                document.getId(),
                document.getDocumentType(),
                document.getFileName(),
                document.getContentType(),
                document.getFileSize(),
                document.getVerificationStatus(),
                document.getVerificationRemarks()
        );
    }
}