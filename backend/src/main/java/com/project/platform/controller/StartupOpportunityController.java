package com.project.platform.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.project.platform.service.StartupOpportunityService;
import com.project.platform.service.StartupOpportunityService.OpportunityResponse;

@RestController
@RequestMapping("/api/startup/opportunities")
@PreAuthorize("hasRole('STARTUP')")
public class StartupOpportunityController {

    private final StartupOpportunityService opportunityService;

    public StartupOpportunityController(
            StartupOpportunityService opportunityService) {
        this.opportunityService = opportunityService;
    }

    @GetMapping
    public ResponseEntity<List<OpportunityResponse>> getMyOpportunities(
            @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(
                opportunityService.getMyOpportunities(principal.getUsername()));
    }
}