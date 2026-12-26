package com.project.platform.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import com.project.platform.service.StartupInvitationService;
import com.project.platform.service.StartupInvitationService.InvitationResponse;

@RestController
@RequestMapping("/api/government/problems/{problemId}/invitations")
@PreAuthorize("hasRole('GOVERNMENT')")
public class GovernmentInvitationController {

    private final StartupInvitationService invitationService;

    public GovernmentInvitationController(StartupInvitationService invitationService) {
        this.invitationService = invitationService;
    }

    @PostMapping("/{matchingResultId}")
    public ResponseEntity<InvitationResponse> invite(
            @AuthenticationPrincipal UserDetails principal,
            @PathVariable UUID problemId,
            @PathVariable UUID matchingResultId,
            @RequestBody InvitationRequest request) {

        InvitationResponse response = invitationService.invite(
                problemId, matchingResultId,
                principal.getUsername(), request.message());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<InvitationResponse>> getInvitations(
            @AuthenticationPrincipal UserDetails principal,
            @PathVariable UUID problemId) {

        return ResponseEntity.ok(invitationService.getGovernmentInvitations(
                problemId, principal.getUsername()));
    }

    public record InvitationRequest(String message) {}
}