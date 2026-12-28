package com.project.platform.service;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.project.platform.entity.DocumentAiAnalysis;
import com.project.platform.entity.GovernmentDocument;
import com.project.platform.entity.StartupDocument;

import com.project.platform.repository.DocumentAiAnalysisRepository;
import com.project.platform.repository.GovernmentDocumentRepository;
import com.project.platform.repository.StartupDocumentRepository;

@Service
public class AdminDocumentAiAnalysisService {

    private final GovernmentDocumentRepository governmentDocumentRepository;
    private final StartupDocumentRepository startupDocumentRepository;
    private final DocumentAiAnalysisRepository analysisRepository;

    private final PdfTextExtractionService pdfTextExtractionService;
    private final DocumentAiAnalysisService documentAiAnalysisService;
    private final DocumentCompletenessAnalysisService completenessAnalysisService;
    private final DocumentInconsistencyAnalysisService inconsistencyAnalysisService;

    private final ObjectMapper objectMapper;

    public AdminDocumentAiAnalysisService(
            GovernmentDocumentRepository governmentDocumentRepository,
            StartupDocumentRepository startupDocumentRepository,
            DocumentAiAnalysisRepository analysisRepository,
            PdfTextExtractionService pdfTextExtractionService,
            DocumentAiAnalysisService documentAiAnalysisService,
            DocumentCompletenessAnalysisService completenessAnalysisService,
            DocumentInconsistencyAnalysisService inconsistencyAnalysisService,
            ObjectMapper objectMapper) {

        this.governmentDocumentRepository = governmentDocumentRepository;
        this.startupDocumentRepository = startupDocumentRepository;
        this.analysisRepository = analysisRepository;
        this.pdfTextExtractionService = pdfTextExtractionService;
        this.documentAiAnalysisService = documentAiAnalysisService;
        this.completenessAnalysisService = completenessAnalysisService;
        this.inconsistencyAnalysisService = inconsistencyAnalysisService;
        this.objectMapper = objectMapper;
    }

    public AnalysisRecord analyze(String ownerType, UUID documentId) {

        String normalizedType = normalize(ownerType);

        GovernmentDocument governmentDocument = null;
        StartupDocument startupDocument = null;

        String documentType;
        String fileName;
        String storageKey;

        if ("GOVERNMENT".equals(normalizedType)) {

            governmentDocument = governmentDocumentRepository.findById(documentId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Government document not found."));

            documentType = governmentDocument.getDocumentType();
            fileName = governmentDocument.getFileName();
            storageKey = governmentDocument.getStorageKey();

        } else if ("STARTUP".equals(normalizedType)) {

            startupDocument = startupDocumentRepository.findById(documentId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Startup document not found."));

            documentType = startupDocument.getDocumentType();
            fileName = startupDocument.getFileName();
            storageKey = startupDocument.getStorageKey();

        } else {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Document owner type must be GOVERNMENT or STARTUP.");
        }

        if (storageKey == null || storageKey.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "This document does not have a privately stored file.");
        }

        if (fileName == null || !fileName.toLowerCase(Locale.ROOT).endsWith(".pdf")) {
            throw new ResponseStatusException(
                    HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                    "PDF documents are currently supported for AI processing. OCR for image and scanned documents is not yet implemented.");
        }

        PdfTextExtractionService.ExtractionResult extraction =
                pdfTextExtractionService.extract(storageKey);

        if (extraction.ocrRequired()) {
            throw new ResponseStatusException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "This PDF contains no selectable text. OCR processing is required before AI analysis.");
        }

        DocumentAiAnalysisService.DocumentAnalysisResult classification =
                documentAiAnalysisService.analyze(
                        extraction.extractedText(),
                        normalizedType,
                        documentType);

        var completeness = completenessAnalysisService.analyze(
                normalizedType,
                documentType,
                extraction.extractedText());

        var inconsistency = inconsistencyAnalysisService.analyze(
                normalizedType,
                documentType,
                extraction.extractedText(),
                classification.analysis(),
                completeness);

        DocumentAiAnalysis saved = new DocumentAiAnalysis();

        saved.setGovernmentDocument(governmentDocument);
        saved.setStartupDocument(startupDocument);
        saved.setDocumentOwnerType(normalizedType);
        saved.setDocumentType(documentType);
        saved.setSourceFileName(fileName);
        saved.setPageCount(extraction.pageCount());

        saved.setClassificationResult(
                objectMapper.valueToTree(classification));

        saved.setCompletenessResult(
                objectMapper.valueToTree(completeness));

        saved.setInconsistencyResult(
                objectMapper.valueToTree(inconsistency));

        saved.setModelName(classification.modelName());

        return toRecord(analysisRepository.saveAndFlush(saved));
    }

    public List<AnalysisRecord> getHistory(
            String ownerType,
            UUID documentId) {

        String normalizedType = normalize(ownerType);

        if ("GOVERNMENT".equals(normalizedType)) {

            if (!governmentDocumentRepository.existsById(documentId)) {
                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Government document not found.");
            }

            return analysisRepository
                    .findByGovernmentDocument_IdOrderByCreatedAtDesc(documentId)
                    .stream()
                    .map(this::toRecord)
                    .toList();
        }

        if ("STARTUP".equals(normalizedType)) {

            if (!startupDocumentRepository.existsById(documentId)) {
                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Startup document not found.");
            }

            return analysisRepository
                    .findByStartupDocument_IdOrderByCreatedAtDesc(documentId)
                    .stream()
                    .map(this::toRecord)
                    .toList();
        }

        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Document owner type must be GOVERNMENT or STARTUP.");
    }

    private String normalize(String value) {
        return value == null
                ? ""
                : value.trim().toUpperCase(Locale.ROOT);
    }

    private AnalysisRecord toRecord(DocumentAiAnalysis analysis) {

        UUID documentId = analysis.getGovernmentDocument() != null
                ? analysis.getGovernmentDocument().getId()
                : analysis.getStartupDocument().getId();

        return new AnalysisRecord(
                analysis.getId(),
                documentId,
                analysis.getDocumentOwnerType(),
                analysis.getDocumentType(),
                analysis.getSourceFileName(),
                analysis.getPageCount(),
                analysis.getClassificationResult(),
                analysis.getCompletenessResult(),
                analysis.getInconsistencyResult(),
                analysis.getModelName(),
                analysis.getCreatedAt());
    }

    public record AnalysisRecord(
            UUID id,
            UUID documentId,
            String ownerType,
            String documentType,
            String fileName,
            Integer pageCount,
            JsonNode classification,
            JsonNode completeness,
            JsonNode inconsistency,
            String modelName,
            java.time.Instant createdAt) {
    }
}