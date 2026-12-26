package com.project.platform.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import com.project.platform.service.ProposalService;

@RestController
@RequestMapping("/api/startup/proposals")
@PreAuthorize("hasRole('STARTUP')")
public class StartupProposalController {

    private final ProposalService proposalService;

    public StartupProposalController(ProposalService proposalService) {
        this.proposalService = proposalService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProposalService.ProposalResponse submitProposal(
            @RequestBody ProposalService.SubmitProposalRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        return proposalService.submitProposal(
                request, userDetails.getUsername());
    }

    @GetMapping
    public List<ProposalService.ProposalResponse> getMyProposals(
            @AuthenticationPrincipal UserDetails userDetails) {

        return proposalService.getStartupProposals(
                userDetails.getUsername());
    }

    @GetMapping("/{proposalId}")
    public ProposalService.ProposalResponse getProposal(
            @PathVariable UUID proposalId,
            @AuthenticationPrincipal UserDetails userDetails) {

        return proposalService.getStartupProposal(
                proposalId, userDetails.getUsername());
    }

    @GetMapping("/{proposalId}/history")
    public List<ProposalService.ProposalHistoryResponse> getProposalHistory(
            @PathVariable UUID proposalId,
            @AuthenticationPrincipal UserDetails userDetails) {

        return proposalService.getStartupProposalHistory(
                proposalId, userDetails.getUsername());
    }
}