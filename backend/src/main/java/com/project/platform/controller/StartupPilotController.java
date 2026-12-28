package com.project.platform.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import com.project.platform.service.PilotProjectService;
import com.project.platform.service.PilotProjectService.PilotProjectResponse;
import com.project.platform.service.PilotProjectService.PilotStatusHistoryResponse;

@RestController
@RequestMapping("/api/startup/pilots")
@PreAuthorize("hasRole('STARTUP')")
public class StartupPilotController {

    private final PilotProjectService pilotService;

    public StartupPilotController(PilotProjectService pilotService) {
        this.pilotService = pilotService;
    }

    @GetMapping
    public ResponseEntity<List<PilotProjectResponse>> getMyPilots(
            @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(pilotService.getStartupPilots(principal.getUsername()));
    }

    @GetMapping("/{pilotId}")
    public ResponseEntity<PilotProjectResponse> getPilot(
            @PathVariable UUID pilotId,
            @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(pilotService.getStartupPilot(pilotId, principal.getUsername()));
    }

    @GetMapping("/{pilotId}/history")
    public ResponseEntity<List<PilotStatusHistoryResponse>> getHistory(
            @PathVariable UUID pilotId,
            @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(pilotService.getStartupPilotHistory(pilotId, principal.getUsername()));
    }
}