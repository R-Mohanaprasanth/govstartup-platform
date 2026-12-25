package com.project.platform.semantic.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.project.platform.semantic.dto.SemanticSearchRequest;
import com.project.platform.semantic.dto.SemanticSearchResult;
import com.project.platform.semantic.service.SemanticEmbeddingService;

@RestController
@RequestMapping("/api/government/semantic-search")
@PreAuthorize("hasRole('GOVERNMENT')")
public class SemanticSearchController {

    private final SemanticEmbeddingService embeddingService;

    public SemanticSearchController(SemanticEmbeddingService embeddingService) {
        this.embeddingService = embeddingService;
    }

    @PostMapping
    public ResponseEntity<List<SemanticSearchResult>> search(
            @Valid @RequestBody SemanticSearchRequest request) {

        int limit = request.limit() == null ? 10 : request.limit();

        List<SemanticSearchResult> results =
                embeddingService.searchVerifiedStartups(
                        request.query(),
                        request.entityType(),
                        limit
                );

        return ResponseEntity.ok(results);
    }
}