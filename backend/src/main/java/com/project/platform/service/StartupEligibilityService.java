package com.project.platform.service;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.project.platform.entity.GovernmentProblem;
import com.project.platform.entity.GovernmentProblemAiAnalysis;
import com.project.platform.entity.ProblemRequirement;
import com.project.platform.entity.ProblemRequiredDocument;
import com.project.platform.entity.Startup;
import com.project.platform.entity.StartupDocument;
import com.project.platform.entity.StartupTechnology;
import com.project.platform.repository.GovernmentProblemAiAnalysisRepository;
import com.project.platform.repository.GovernmentProblemRepository;
import com.project.platform.repository.ProblemRequirementRepository;
import com.project.platform.repository.ProblemRequiredDocumentRepository;
import com.project.platform.repository.StartupDocumentRepository;
import com.project.platform.repository.StartupRepository;
import com.project.platform.repository.StartupTechnologyRepository;

@Service
@Transactional(readOnly = true)
public class StartupEligibilityService {

    private final StartupRepository startupRepository;
    private final GovernmentProblemRepository problemRepository;
    private final StartupDocumentRepository startupDocumentRepository;
    private final ProblemRequiredDocumentRepository requiredDocumentRepository;
    private final ProblemRequirementRepository requirementRepository;
    private final GovernmentProblemAiAnalysisRepository analysisRepository;
    private final StartupTechnologyRepository technologyRepository;

    public StartupEligibilityService(
            StartupRepository startupRepository,
            GovernmentProblemRepository problemRepository,
            StartupDocumentRepository startupDocumentRepository,
            ProblemRequiredDocumentRepository requiredDocumentRepository,
            ProblemRequirementRepository requirementRepository,
            GovernmentProblemAiAnalysisRepository analysisRepository,
            StartupTechnologyRepository technologyRepository) {

        this.startupRepository = startupRepository;
        this.problemRepository = problemRepository;
        this.startupDocumentRepository = startupDocumentRepository;
        this.requiredDocumentRepository = requiredDocumentRepository;
        this.requirementRepository = requirementRepository;
        this.analysisRepository = analysisRepository;
        this.technologyRepository = technologyRepository;
    }

    public EligibilityResult evaluate(UUID problemId, UUID startupId) {

        GovernmentProblem problem = problemRepository.findById(problemId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Government problem not found."));

        Startup startup = startupRepository.findById(startupId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Startup not found."));

        List<String> rejectionReasons = new ArrayList<>();
        List<String> compatibilityNotes = new ArrayList<>();
        List<String> manualReviewItems = new ArrayList<>();
        List<String> matchedTechnologies = new ArrayList<>();
        List<String> missingTechnologies = new ArrayList<>();

        // 1. Startup verification is a mandatory eligibility condition.
        boolean verified = "VERIFIED".equalsIgnoreCase(
                startup.getVerificationStatus());

        if (!verified) {
            rejectionReasons.add(
                    "Startup verification is not complete. Current status: "
                    + startup.getVerificationStatus());
        }

        // 2. Validate all mandatory problem-specific documents.
        List<StartupDocument> startupDocuments =
                startupDocumentRepository.findByStartupId(startupId);

        List<ProblemRequiredDocument> requiredDocuments =
                requiredDocumentRepository.findByProblemIdAndMandatory(
                        problemId, true);

        for (ProblemRequiredDocument required : requiredDocuments) {

            String requiredType = normalize(required.getDocumentType());

            boolean documentVerified = startupDocuments.stream()
                    .filter(document -> normalize(document.getDocumentType())
                            .equals(requiredType))
                    .anyMatch(document -> "VERIFIED".equalsIgnoreCase(
                            document.getVerificationStatus()));

            if (!documentVerified) {
                rejectionReasons.add(
                        "Mandatory document is missing or not verified: "
                        + required.getDocumentType());
            }
        }

        // 3. Evaluate domain compatibility.
        GovernmentProblemAiAnalysis analysis =
                analysisRepository.findByProblem_Id(problemId).orElse(null);

        String requiredDomain = analysis != null
                && hasText(analysis.getDomain())
                ? analysis.getDomain()
                : problem.getDomain();

        boolean domainCompatible = matches(
                startup.getSector(), requiredDomain);

        if (domainCompatible) {
            compatibilityNotes.add(
                    "Startup sector is compatible with the problem domain.");
        } else {
            compatibilityNotes.add(
                    "Startup sector does not currently match the problem domain. "
                    + "This is a ranking consideration, not an automatic rejection.");
        }

        // 4. Evaluate required technology compatibility.
        List<String> requiredTechnologies = analysis == null
                || analysis.getRequiredTechnologies() == null
                ? List.of()
                : analysis.getRequiredTechnologies();

        List<StartupTechnology> startupTechnologies =
                technologyRepository.findByStartupId(startupId);

        List<String> availableTechnologies = startupTechnologies.stream()
                .map(StartupTechnology::getTechnologyName)
                .filter(StartupEligibilityService::hasText)
                .toList();

        for (String requiredTechnology : requiredTechnologies) {

            boolean found = availableTechnologies.stream()
                    .anyMatch(available ->
                            matches(available, requiredTechnology));

            if (found) {
                matchedTechnologies.add(requiredTechnology);
            } else {
                missingTechnologies.add(requiredTechnology);
            }
        }

        compatibilityNotes.add(
                "Technology compatibility: "
                + matchedTechnologies.size() + " of "
                + requiredTechnologies.size() + " required technologies matched.");

        // 5. Identify mandatory textual eligibility requirements.
        // These require manual review because they cannot be reliably
        // confirmed through the current automated eligibility checks.
        List<ProblemRequirement> requirements =
                requirementRepository.findByProblemIdAndMandatory(
                        problemId, true);

        for (ProblemRequirement requirement : requirements) {
            if ("ELIGIBILITY".equalsIgnoreCase(
                    requirement.getRequirementType())
                    && hasText(requirement.getDescription())) {

                manualReviewItems.add(requirement.getDescription());
            }
        }

        // 6. Unresolved manual-review items must not be marked eligible.
        boolean manualReviewPending = !manualReviewItems.isEmpty();

        if (manualReviewPending) {
            rejectionReasons.add(
                    "Eligibility cannot be confirmed until mandatory "
                    + "requirements receive manual review.");
        }

        boolean eligible = rejectionReasons.isEmpty()
                && !manualReviewPending;

        return new EligibilityResult(
                startupId,
                eligible ? "ELIGIBLE" : "INELIGIBLE",
                eligible,
                rejectionReasons,
                compatibilityNotes,
                manualReviewItems,
                domainCompatible,
                matchedTechnologies,
                missingTechnologies
        );
    }

    private static boolean matches(String first, String second) {

        if (!hasText(first) || !hasText(second)) {
            return false;
        }

        String normalizedFirst = normalize(first);
        String normalizedSecond = normalize(second);

        return normalizedFirst.equals(normalizedSecond)
                || normalizedFirst.contains(normalizedSecond)
                || normalizedSecond.contains(normalizedFirst);
    }

    private static String normalize(String value) {

        if (value == null) {
            return "";
        }

        return Normalizer.normalize(value, Normalizer.Form.NFKC)
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", " ")
                .trim();
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    public record EligibilityResult(
            UUID startupId,
            String eligibilityStatus,
            boolean eligible,
            List<String> rejectionReasons,
            List<String> compatibilityNotes,
            List<String> manualReviewItems,
            boolean domainCompatible,
            List<String> matchedTechnologies,
            List<String> missingTechnologies
    ) {}
}