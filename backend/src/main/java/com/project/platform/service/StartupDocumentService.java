package com.project.platform.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.project.platform.entity.StartupDocument;
import com.project.platform.repository.StartupDocumentRepository;

@Service
@Transactional(readOnly = true)
public class StartupDocumentService {

    private final StartupDocumentRepository documentRepository;

    public StartupDocumentService(StartupDocumentRepository documentRepository) {
        this.documentRepository = documentRepository;
    }

    public List<StartupDocument> findByStartupId(UUID startupId) {
        return documentRepository.findByStartupId(startupId);
    }

    @Transactional
    public StartupDocument save(StartupDocument document) {
        return documentRepository.save(document);
    }
}