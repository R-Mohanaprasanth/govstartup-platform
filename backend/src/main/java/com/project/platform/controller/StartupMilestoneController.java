package com.project.platform.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import com.project.platform.service.PilotMilestoneService;
import com.project.platform.service.PilotMilestoneService.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/startup/pilots/{pilotId}/milestones")
@PreAuthorize("hasRole('STARTUP')")
public class StartupMilestoneController {

    private final PilotMilestoneService milestoneService;

    public StartupMilestoneController(
            PilotMilestoneService milestoneService) {
        this.milestoneService = milestoneService;
    }

    @GetMapping
    public ResponseEntity<List<MilestoneResponse>> getMilestones(
            @PathVariable UUID pilotId,
            @AuthenticationPrincipal UserDetails principal) {

        return ResponseEntity.ok(
                milestoneService.getStartupMilestones(
                        pilotId, principal.getUsername()));
    }

    @PatchMapping("/{milestoneId}/progress")
    public ResponseEntity<MilestoneResponse> updateProgress(
            @PathVariable UUID pilotId,
            @PathVariable UUID milestoneId,
            @RequestBody @Valid UpdateMilestoneProgressRequest request,
            @AuthenticationPrincipal UserDetails principal) {

        return ResponseEntity.ok(
                milestoneService.updateProgress(
                        pilotId, milestoneId, request, principal.getUsername()));
    }

    @GetMapping("/{milestoneId}/history")
    public ResponseEntity<List<MilestoneHistoryResponse>> getHistory(
            @PathVariable UUID pilotId,
            @PathVariable UUID milestoneId,
            @AuthenticationPrincipal UserDetails principal) {

        return ResponseEntity.ok(
                milestoneService.getStartupHistory(
                        pilotId, milestoneId, principal.getUsername()));
    }
}