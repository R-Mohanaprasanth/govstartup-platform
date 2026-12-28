package com.project.platform.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import com.project.platform.service.PilotMilestoneService;
import com.project.platform.service.PilotMilestoneService.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/government/pilots/{pilotId}/milestones")
@PreAuthorize("hasRole('GOVERNMENT')")
public class GovernmentMilestoneController {

    private final PilotMilestoneService milestoneService;

    public GovernmentMilestoneController(
            PilotMilestoneService milestoneService) {
        this.milestoneService = milestoneService;
    }

    @PostMapping
    public ResponseEntity<MilestoneResponse> createMilestone(
            @PathVariable UUID pilotId,
            @RequestBody @Valid CreateMilestoneRequest request,
            @AuthenticationPrincipal UserDetails principal) {

        return ResponseEntity.status(HttpStatus.CREATED).body(
                milestoneService.createMilestone(
                        pilotId, request, principal.getUsername()));
    }

    @GetMapping
    public ResponseEntity<List<MilestoneResponse>> getMilestones(
            @PathVariable UUID pilotId,
            @AuthenticationPrincipal UserDetails principal) {

        return ResponseEntity.ok(
                milestoneService.getGovernmentMilestones(
                        pilotId, principal.getUsername()));
    }

    @PatchMapping("/{milestoneId}/review")
    public ResponseEntity<MilestoneResponse> reviewMilestone(
            @PathVariable UUID pilotId,
            @PathVariable UUID milestoneId,
            @RequestBody @Valid ReviewMilestoneRequest request,
            @AuthenticationPrincipal UserDetails principal) {

        return ResponseEntity.ok(
                milestoneService.reviewMilestone(
                        pilotId, milestoneId, request, principal.getUsername()));
    }

    @GetMapping("/{milestoneId}/history")
    public ResponseEntity<List<MilestoneHistoryResponse>> getHistory(
            @PathVariable UUID pilotId,
            @PathVariable UUID milestoneId,
            @AuthenticationPrincipal UserDetails principal) {

        return ResponseEntity.ok(
                milestoneService.getGovernmentHistory(
                        pilotId, milestoneId, principal.getUsername()));
    }
}