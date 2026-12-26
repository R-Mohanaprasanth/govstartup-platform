package com.project.platform.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import com.project.platform.service.StartupInvitationService;
import com.project.platform.service.StartupInvitationService.InvitationResponse;

@RestController
@RequestMapping("/api/startup/invitations")
@PreAuthorize("hasRole('STARTUP')")
public class StartupInvitationController {

    private final StartupInvitationService invitationService;

    public StartupInvitationController(StartupInvitationService invitationService) {
        this.invitationService = invitationService;
    }

    @GetMapping
    public ResponseEntity<List<InvitationResponse>> getInvitations(
            @AuthenticationPrincipal UserDetails principal) {

        return ResponseEntity.ok(
                invitationService.getStartupInvitations(principal.getUsername()));
    }

    @PatchMapping("/{invitationId}/response")
    public ResponseEntity<InvitationResponse> respond(
            @AuthenticationPrincipal UserDetails principal,
            @PathVariable UUID invitationId,
            @RequestBody InvitationResponseRequest request) {

        return ResponseEntity.ok(invitationService.respond(
                invitationId, principal.getUsername(), request.status()));
    }

    public record InvitationResponseRequest(String status) {}
}