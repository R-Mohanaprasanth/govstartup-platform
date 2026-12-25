package com.project.platform.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.project.platform.entity.StartupProduct;
import com.project.platform.repository.StartupProductRepository;
import com.project.platform.semantic.service.SemanticEmbeddingService;

@Service
@Transactional(readOnly = true)
public class StartupProductService {

    private final StartupProductRepository productRepository;
    private final SemanticEmbeddingService embeddingService;

    public StartupProductService(
            StartupProductRepository productRepository,
            SemanticEmbeddingService embeddingService) {
        this.productRepository = productRepository;
        this.embeddingService = embeddingService;
    }

    public List<StartupProduct> findByStartupId(UUID startupId) {
        return productRepository.findByStartupId(startupId);
    }

    public List<StartupProduct> findByStage(String stage) {
        return productRepository.findByStage(stage.toUpperCase());
    }

    @Transactional
    public StartupProduct save(StartupProduct product) {
        StartupProduct saved = productRepository.save(product);

        String sourceText = String.join(" ",
                saved.getName(),
                saved.getDescription(),
                saved.getStage()
        );

        embeddingService.generateAndSave(
                "STARTUP_PRODUCT",
                saved.getId(),
                sourceText
        );

        return saved;
    }
}