package com.project.platform.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import com.project.platform.service.PilotProjectService;
import com.project.platform.service.PilotProjectService.CreatePilotRequest;
import com.project.platform.service.PilotProjectService.UpdatePilotStatusRequest;
import com.project.platform.service.PilotProjectService.PilotProjectResponse;
import com.project.platform.service.PilotProjectService.PilotStatusHistoryResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/government/pilots")
@PreAuthorize("hasRole('GOVERNMENT')")
public class GovernmentPilotController {

    private final PilotProjectService pilotService;

    public GovernmentPilotController(PilotProjectService pilotService) {
        this.pilotService = pilotService;
    }

    @PostMapping("/from-proposal/{proposalId}")
    public ResponseEntity<PilotProjectResponse> createPilot(
            @PathVariable UUID proposalId,
            @RequestBody @Valid CreatePilotRequest request,
            @AuthenticationPrincipal UserDetails principal) {

        PilotProjectResponse response = pilotService.createPilot(
                proposalId, request, principal.getUsername());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<PilotProjectResponse>> getMyPilots(
            @AuthenticationPrincipal UserDetails principal) {

        return ResponseEntity.ok(
                pilotService.getGovernmentPilots(principal.getUsername()));
    }

    @GetMapping("/{pilotId}")
    public ResponseEntity<PilotProjectResponse> getPilot(
            @PathVariable UUID pilotId,
            @AuthenticationPrincipal UserDetails principal) {

        return ResponseEntity.ok(
                pilotService.getGovernmentPilot(
                        pilotId, principal.getUsername()));
    }

    @PatchMapping("/{pilotId}/status")
    public ResponseEntity<PilotProjectResponse> updateStatus(
            @PathVariable UUID pilotId,
            @RequestBody @Valid UpdatePilotStatusRequest request,
            @AuthenticationPrincipal UserDetails principal) {

        return ResponseEntity.ok(
                pilotService.updateStatus(
                        pilotId, request, principal.getUsername()));
    }

    @GetMapping("/{pilotId}/history")
    public ResponseEntity<List<PilotStatusHistoryResponse>> getHistory(
            @PathVariable UUID pilotId,
            @AuthenticationPrincipal UserDetails principal) {

        return ResponseEntity.ok(
                pilotService.getGovernmentPilotHistory(
                        pilotId, principal.getUsername()));
    }
}