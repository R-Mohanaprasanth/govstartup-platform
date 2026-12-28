package com.project.platform.entity;

import java.time.Instant;
import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.fasterxml.jackson.databind.JsonNode;

import jakarta.persistence.*;

@Entity
@Table(name = "document_ai_analyses")
public class DocumentAiAnalysis {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "government_document_id")
    private GovernmentDocument governmentDocument;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "startup_document_id")
    private StartupDocument startupDocument;

    @Column(name = "document_owner_type", nullable = false, length = 20)
    private String documentOwnerType;

    @Column(name = "document_type", nullable = false, length = 40)
    private String documentType;

    @Column(name = "source_file_name", nullable = false, length = 255)
    private String sourceFileName;

    @Column(name = "page_count", nullable = false)
    private Integer pageCount;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "classification_result", nullable = false, columnDefinition = "jsonb")
    private JsonNode classificationResult;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "completeness_result", nullable = false, columnDefinition = "jsonb")
    private JsonNode completenessResult;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "inconsistency_result", nullable = false, columnDefinition = "jsonb")
    private JsonNode inconsistencyResult;

    @Column(name = "model_name", nullable = false, length = 100)
    private String modelName;

    @Column(name = "created_at", insertable = false, updatable = false)
    private Instant createdAt;

    public DocumentAiAnalysis() {}

    public UUID getId() { return id; }

    public GovernmentDocument getGovernmentDocument() { return governmentDocument; }
    public void setGovernmentDocument(GovernmentDocument value) {
        this.governmentDocument = value;
    }

    public StartupDocument getStartupDocument() { return startupDocument; }
    public void setStartupDocument(StartupDocument value) {
        this.startupDocument = value;
    }

    public String getDocumentOwnerType() { return documentOwnerType; }
    public void setDocumentOwnerType(String value) { this.documentOwnerType = value; }

    public String getDocumentType() { return documentType; }
    public void setDocumentType(String value) { this.documentType = value; }

    public String getSourceFileName() { return sourceFileName; }
    public void setSourceFileName(String value) { this.sourceFileName = value; }

    public Integer getPageCount() { return pageCount; }
    public void setPageCount(Integer value) { this.pageCount = value; }

    public JsonNode getClassificationResult() { return classificationResult; }
    public void setClassificationResult(JsonNode value) {
        this.classificationResult = value;
    }

    public JsonNode getCompletenessResult() { return completenessResult; }
    public void setCompletenessResult(JsonNode value) {
        this.completenessResult = value;
    }

    public JsonNode getInconsistencyResult() { return inconsistencyResult; }
    public void setInconsistencyResult(JsonNode value) {
        this.inconsistencyResult = value;
    }

    public String getModelName() { return modelName; }
    public void setModelName(String value) { this.modelName = value; }

    public Instant getCreatedAt() { return createdAt; }
}