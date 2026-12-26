package com.project.platform.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import com.project.platform.service.ProposalService;

@RestController
@RequestMapping("/api/government/proposals")
@PreAuthorize("hasRole('GOVERNMENT')")
public class GovernmentProposalController {

    private final ProposalService proposalService;

    public GovernmentProposalController(ProposalService proposalService) {
        this.proposalService = proposalService;
    }

    @GetMapping
    public List<ProposalService.ProposalResponse> getReceivedProposals(
            @AuthenticationPrincipal UserDetails userDetails) {

        return proposalService.getGovernmentProposals(
                userDetails.getUsername());
    }

    @PatchMapping("/{proposalId}/review")
    public ProposalService.ProposalResponse reviewProposal(
            @PathVariable UUID proposalId,
            @RequestBody ProposalService.ReviewProposalRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        return proposalService.reviewProposal(
                proposalId,
                request,
                userDetails.getUsername());
    }

    @GetMapping("/{proposalId}/history")
    public List<ProposalService.ProposalHistoryResponse> getProposalHistory(
            @PathVariable UUID proposalId,
            @AuthenticationPrincipal UserDetails userDetails) {

        return proposalService.getGovernmentProposalHistory(
                proposalId, userDetails.getUsername());
    }
}