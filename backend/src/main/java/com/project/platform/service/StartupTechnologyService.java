package com.project.platform.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.project.platform.entity.StartupTechnology;
import com.project.platform.repository.StartupTechnologyRepository;
import com.project.platform.semantic.service.SemanticEmbeddingService;

@Service
@Transactional(readOnly = true)
public class StartupTechnologyService {

    private final StartupTechnologyRepository technologyRepository;
    private final SemanticEmbeddingService embeddingService;

    public StartupTechnologyService(
            StartupTechnologyRepository technologyRepository,
            SemanticEmbeddingService embeddingService) {
        this.technologyRepository = technologyRepository;
        this.embeddingService = embeddingService;
    }

    public List<StartupTechnology> findByStartupId(UUID startupId) {
        return technologyRepository.findByStartupId(startupId);
    }

    public List<StartupTechnology> findByTechnologyName(String name) {
        return technologyRepository.findByTechnologyNameIgnoreCase(name);
    }

    @Transactional
    public StartupTechnology save(StartupTechnology technology) {
        StartupTechnology saved = technologyRepository.save(technology);

        embeddingService.generateAndSave(
                "STARTUP_TECHNOLOGY",
                saved.getId(),
                saved.getTechnologyName()
        );

        return saved;
    }
}