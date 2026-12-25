
package com.project.platform.semantic.service;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import org.springframework.stereotype.Service;

import com.project.platform.entity.GovernmentProblem;
import com.project.platform.entity.StartupProduct;
import com.project.platform.entity.StartupTechnology;
import com.project.platform.repository.GovernmentProblemRepository;
import com.project.platform.repository.StartupProductRepository;
import com.project.platform.repository.StartupTechnologyRepository;

@Service
public class SemanticEmbeddingBackfillService {

    private final AtomicBoolean running = new AtomicBoolean(false);

    private final GovernmentProblemRepository governmentProblemRepository;
    private final StartupProductRepository startupProductRepository;
    private final StartupTechnologyRepository startupTechnologyRepository;
    private final SemanticEmbeddingService embeddingService;

    public SemanticEmbeddingBackfillService(
            GovernmentProblemRepository governmentProblemRepository,
            StartupProductRepository startupProductRepository,
            StartupTechnologyRepository startupTechnologyRepository,
            SemanticEmbeddingService embeddingService) {

        this.governmentProblemRepository = governmentProblemRepository;
        this.startupProductRepository = startupProductRepository;
        this.startupTechnologyRepository = startupTechnologyRepository;
        this.embeddingService = embeddingService;
    }

    public int backfillAll() {
        if (!running.compareAndSet(false, true)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A semantic backfill is already running.");
        }

        try {
            return performBackfill();
        } finally {
            running.set(false);
        }
    }

    public boolean isRunning() {
        return running.get();
    }

    private int performBackfill() {
        int processed = 0;

        List<GovernmentProblem> problems =
                governmentProblemRepository.findAll();

        for (GovernmentProblem problem : problems) {
            String sourceText = buildText(
                    "Title", problem.getTitle(),
                    "Description", problem.getDescription(),
                    "Domain", problem.getDomain()
            );

            embeddingService.generateAndSave(
                    "GOVERNMENT_PROBLEM",
                    problem.getId(),
                    sourceText
            );

            processed++;
        }

        List<StartupProduct> products =
                startupProductRepository.findAll();

        for (StartupProduct product : products) {
            String sourceText = buildText(
                    "Product", product.getName(),
                    "Description", product.getDescription(),
                    "Stage", product.getStage()
            );

            embeddingService.generateAndSave(
                    "STARTUP_PRODUCT",
                    product.getId(),
                    sourceText
            );

            processed++;
        }

        List<StartupTechnology> technologies =
                startupTechnologyRepository.findAll();

        for (StartupTechnology technology : technologies) {
            String sourceText = buildText(
                    "Technology", technology.getTechnologyName()
            );

            embeddingService.generateAndSave(
                    "STARTUP_TECHNOLOGY",
                    technology.getId(),
                    sourceText
            );

            processed++;
        }

        return processed;
    }

    private String buildText(String... fields) {
        StringBuilder text = new StringBuilder();

        for (int i = 0; i < fields.length; i += 2) {
            String label = fields[i];
            String value = fields[i + 1];

            if (value != null && !value.isBlank()) {
                if (!text.isEmpty()) {
                    text.append(". ");
                }

                text.append(label)
                        .append(": ")
                        .append(value.trim());
            }
        }

        return text.toString();
    }
}
