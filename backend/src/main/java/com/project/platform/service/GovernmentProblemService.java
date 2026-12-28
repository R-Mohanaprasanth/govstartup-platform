package com.project.platform.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.project.platform.entity.GovernmentProblem;
import com.project.platform.repository.GovernmentProblemRepository;
import com.project.platform.repository.StartupRepository;
import com.project.platform.entity.Startup;
import com.project.platform.semantic.service.SemanticEmbeddingService;

@Service
@Transactional(readOnly = true)
public class GovernmentProblemService {

    private final GovernmentProblemRepository problemRepository;
    private final SemanticEmbeddingService embeddingService;
    private final StartupRepository startupRepository;
    private final NotificationService notificationService;

    public GovernmentProblemService(
            GovernmentProblemRepository problemRepository,
            SemanticEmbeddingService embeddingService,
            StartupRepository startupRepository,
            NotificationService notificationService) {
        this.problemRepository = problemRepository;
        this.embeddingService = embeddingService;
        this.startupRepository = startupRepository;
        this.notificationService = notificationService;
    }

    public Optional<GovernmentProblem> findById(UUID problemId) {
        return problemRepository.findById(problemId);
    }

    public Optional<GovernmentProblem> findByIdAndDepartmentId(
            UUID problemId, UUID departmentId) {
        return problemRepository.findByIdAndDepartmentId(
                problemId, departmentId);
    }

    public List<GovernmentProblem> findByDepartment(UUID departmentId) {
        return problemRepository.findByDepartmentId(departmentId);
    }

    public List<GovernmentProblem> findByStatus(String status) {
        return problemRepository.findByStatus(status.toUpperCase());
    }

    public List<GovernmentProblem> findByDomain(String domain) {
        return problemRepository.findByDomainIgnoreCase(domain);
    }

    public long countAll() {
        return problemRepository.count();
    }

    @Transactional
    public GovernmentProblem save(GovernmentProblem problem) {
        boolean newlyPublished = problem.getId() == null
                && "OPEN".equalsIgnoreCase(problem.getStatus());

        GovernmentProblem saved = problemRepository.save(problem);

        if (newlyPublished) {
            List<Startup> verifiedStartups =
                    startupRepository.findByVerificationStatusAndUser_EnabledTrue("VERIFIED");

            for (Startup startup : verifiedStartups) {
                notificationService.createNotification(
                        startup.getUser().getId(),
                        "New government problem published",
                        "A new government problem is available: " + saved.getTitle(),
                        "PROBLEM",
                        "GOVERNMENT_PROBLEM",
                        saved.getId());
            }
        }

        String sourceText = String.join(" ",
                saved.getTitle(),
                saved.getDescription(),
                saved.getDomain()
        );

        embeddingService.generateAndSave(
                "GOVERNMENT_PROBLEM",
                saved.getId(),
                sourceText
        );

        return saved;
    }
}