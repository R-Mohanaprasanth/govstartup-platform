package com.project.platform.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.project.platform.entity.*;
import com.project.platform.repository.*;

@Service
@Transactional
public class PilotKpiService {

    private static final Set<String> DIRECTIONS =
            Set.of("HIGHER_IS_BETTER", "LOWER_IS_BETTER");

    private static final Set<String> FREQUENCIES =
            Set.of("WEEKLY", "MONTHLY", "QUARTERLY", "ONE_TIME");

    private static final Set<String> REVIEW_DECISIONS =
            Set.of("VERIFIED", "REVISION_REQUIRED");

    private final PilotProjectRepository pilotRepository;
    private final PilotKpiRepository kpiRepository;
    private final PilotKpiMeasurementRepository measurementRepository;
    private final PilotKpiMeasurementHistoryRepository historyRepository;
    private final UserService userService;
    private final GovernmentDepartmentService departmentService;
    private final StartupService startupService;
    private final AuditLogService auditLogService;
    private final NotificationService notificationService;

    public PilotKpiService(
            PilotProjectRepository pilotRepository,
            PilotKpiRepository kpiRepository,
            PilotKpiMeasurementRepository measurementRepository,
            PilotKpiMeasurementHistoryRepository historyRepository,
            UserService userService,
            GovernmentDepartmentService departmentService,
            StartupService startupService,
            AuditLogService auditLogService,
            NotificationService notificationService) {
        this.pilotRepository = pilotRepository;
        this.kpiRepository = kpiRepository;
        this.measurementRepository = measurementRepository;
        this.historyRepository = historyRepository;
        this.userService = userService;
        this.departmentService = departmentService;
        this.startupService = startupService;
        this.auditLogService = auditLogService;
        this.notificationService = notificationService;
    }

    public KpiResponse createKpi(
            UUID pilotId, CreateKpiRequest request, String email) {

        User officer = getUser(email);
        GovernmentDepartment department = getDepartment(officer);

        if (request == null) {
            throw badRequest("KPI details are required.");
        }

        PilotProject pilot = findGovernmentPilot(pilotId, department.getId());

        if (Set.of("COMPLETED", "CANCELLED").contains(pilot.getStatus())) {
            throw badRequest("KPIs cannot be added to a completed or cancelled pilot.");
        }

        validateCreateRequest(request);

        if (kpiRepository.existsByPilotProjectIdAndNameIgnoreCase(
                pilotId, request.name().trim())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "A KPI with this name already exists.");
        }

        PilotKpi kpi = new PilotKpi();
        kpi.setPilotProject(pilot);
        kpi.setCreatedBy(officer);
        kpi.setName(request.name().trim());
        kpi.setDescription(request.description().trim());
        kpi.setUnit(request.unit().trim());
        kpi.setBaselineValue(request.baselineValue());
        kpi.setTargetValue(request.targetValue());
        kpi.setDirection(request.direction().trim().toUpperCase());
        kpi.setMeasurementFrequency(
                request.measurementFrequency().trim().toUpperCase());
        kpi.setActive(true);

        Instant now = Instant.now();
        kpi.setCreatedAt(now);
        kpi.setUpdatedAt(now);

        PilotKpi saved = kpiRepository.save(kpi);

        auditLogService.log(
                officer,
                "KPI_CREATED",
                "PILOT_KPI",
                saved.getId(),
                "Created KPI '" + saved.getName()
                        + "' for pilot project " + pilot.getId());

        User startupUser = pilot.getProposal().getInvitation()
                .getMatchingResult().getStartup().getUser();

        notificationService.createNotification(
                startupUser.getId(),
                "New pilot KPI created",
                "A new KPI '" + saved.getName()
                        + "' was added to your pilot project.",
                "KPI",
                "PILOT_KPI",
                saved.getId());

        return toKpiResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<KpiResponse> getGovernmentKpis(UUID pilotId, String email) {
        GovernmentDepartment department = getDepartment(getUser(email));
        findGovernmentPilot(pilotId, department.getId());

        return kpiRepository.findByPilotProjectIdOrderByCreatedAtAsc(pilotId)
                .stream().map(this::toKpiResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<KpiResponse> getStartupKpis(UUID pilotId, String email) {
        Startup startup = getStartup(getUser(email));
        findStartupPilot(pilotId, startup.getId());

        return kpiRepository.findByPilotProjectIdOrderByCreatedAtAsc(pilotId)
                .stream().map(this::toKpiResponse).toList();
    }

    public MeasurementResponse submitMeasurement(
            UUID pilotId, UUID kpiId,
            SubmitMeasurementRequest request, String email) {

        User user = getUser(email);
        Startup startup = getStartup(user);
        PilotProject pilot = findStartupPilot(pilotId, startup.getId());

        if (request == null || request.measuredValue() == null
                || request.measurementDate() == null) {
            throw badRequest("Measured value and measurement date are required.");
        }

        PilotKpi kpi = findKpi(kpiId, pilotId);

        if (!Boolean.TRUE.equals(kpi.getActive())) {
            throw badRequest("This KPI is inactive.");
        }

        if (Set.of("COMPLETED", "CANCELLED").contains(pilot.getStatus())) {
            throw badRequest("Measurements cannot be submitted for a completed or cancelled pilot.");
        }

        if (request.measuredValue().abs().compareTo(new BigDecimal("99999999999.9999")) > 0) {
            throw badRequest("Measured value exceeds the supported range.");
        }

        LocalDate date = request.measurementDate();

        if (date.isBefore(pilot.getStartDate())
                || date.isAfter(pilot.getExpectedEndDate())
                || date.isAfter(LocalDate.now())) {
            throw badRequest(
                    "Measurement date must be within the pilot period and cannot be in the future.");
        }

        if (request.comments() != null && request.comments().length() > 10000) {
            throw badRequest("Measurement comments are too long.");
        }

        PilotKpiMeasurement measurement = new PilotKpiMeasurement();
        measurement.setKpi(kpi);
        measurement.setSubmittedBy(user);
        measurement.setMeasuredValue(request.measuredValue());
        measurement.setMeasurementDate(date);
        measurement.setComments(clean(request.comments()));
        measurement.setStatus("SUBMITTED");

        Instant now = Instant.now();
        measurement.setCreatedAt(now);
        measurement.setUpdatedAt(now);

        PilotKpiMeasurement saved = measurementRepository.save(measurement);

        recordHistory(saved, user, null, saved.getMeasuredValue(),
                null, "SUBMITTED", "Measurement submitted.");

        auditLogService.log(
                user,
                "KPI_MEASUREMENT_SUBMITTED",
                "PILOT_KPI_MEASUREMENT",
                saved.getId(),
                "Submitted measurement " + saved.getMeasuredValue()
                        + " " + kpi.getUnit() + " for KPI '" + kpi.getName() + "'");

        User governmentUser = pilot.getProposal().getInvitation()
                .getMatchingResult().getProblem().getDepartment().getUser();

        notificationService.createNotification(
                governmentUser.getId(),
                "New KPI measurement submitted",
                startup.getName() + " submitted a measurement for KPI '"
                        + kpi.getName() + "'.",
                "KPI",
                "PILOT_KPI_MEASUREMENT",
                saved.getId());

        return toMeasurementResponse(saved);
    }

    public MeasurementResponse reviewMeasurement(
            UUID pilotId, UUID kpiId, UUID measurementId,
            ReviewMeasurementRequest request, String email) {

        User officer = getUser(email);
        GovernmentDepartment department = getDepartment(officer);
        findGovernmentPilot(pilotId, department.getId());

        if (request == null || request.decision() == null
                || request.decision().isBlank()) {
            throw badRequest("A review decision is required.");
        }

        String decision = request.decision().trim().toUpperCase();

        if (!REVIEW_DECISIONS.contains(decision)) {
            throw badRequest("Decision must be VERIFIED or REVISION_REQUIRED.");
        }

        PilotKpi kpi = findKpi(kpiId, pilotId);

        PilotKpiMeasurement measurement = measurementRepository
                .findByIdAndKpiId(measurementId, kpi.getId())
                .orElseThrow(() -> notFound("KPI measurement not found."));

        if (!"SUBMITTED".equals(measurement.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only submitted measurements can be reviewed.");
        }

        if (request.comments() != null && request.comments().length() > 10000) {
            throw badRequest("Review comments are too long.");
        }

        String previousStatus = measurement.getStatus();
        measurement.setStatus(decision);
        measurement.setReviewedBy(officer);
        measurement.setReviewComments(clean(request.comments()));
        measurement.setReviewedAt(Instant.now());
        measurement.setUpdatedAt(Instant.now());

        PilotKpiMeasurement saved = measurementRepository.save(measurement);

        recordHistory(saved, officer, saved.getMeasuredValue(),
                saved.getMeasuredValue(), previousStatus, decision,
                clean(request.comments()));

        auditLogService.log(
                officer,
                "KPI_MEASUREMENT_" + decision,
                "PILOT_KPI_MEASUREMENT",
                saved.getId(),
                "Government reviewed measurement for KPI '" + kpi.getName()
                        + "' and set status to " + decision);

        User startupUser = saved.getKpi().getPilotProject().getProposal()
                .getInvitation().getMatchingResult().getStartup().getUser();

        notificationService.createNotification(
                startupUser.getId(),
                "KPI measurement review completed",
                "Your measurement for KPI '" + kpi.getName()
                        + "' was " + decision.replace("_", " ").toLowerCase()
                        + (request.comments() == null || request.comments().isBlank()
                                ? "."
                                : ". Government comments: " + request.comments().trim()),
                "KPI",
                "PILOT_KPI_MEASUREMENT",
                saved.getId());

        return toMeasurementResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<MeasurementResponse> getGovernmentMeasurements(
            UUID pilotId, UUID kpiId, String email) {

        GovernmentDepartment department = getDepartment(getUser(email));
        findGovernmentPilot(pilotId, department.getId());
        findKpi(kpiId, pilotId);

        return getMeasurements(kpiId);
    }

    @Transactional(readOnly = true)
    public List<MeasurementResponse> getStartupMeasurements(
            UUID pilotId, UUID kpiId, String email) {

        Startup startup = getStartup(getUser(email));
        findStartupPilot(pilotId, startup.getId());
        findKpi(kpiId, pilotId);

        return getMeasurements(kpiId);
    }

    @Transactional(readOnly = true)
    public List<MeasurementHistoryResponse> getGovernmentHistory(
            UUID pilotId, UUID kpiId, UUID measurementId, String email) {

        GovernmentDepartment department = getDepartment(getUser(email));
        findGovernmentPilot(pilotId, department.getId());
        findMeasurement(kpiId, pilotId, measurementId);

        return getHistory(measurementId);
    }

    @Transactional(readOnly = true)
    public List<MeasurementHistoryResponse> getStartupHistory(
            UUID pilotId, UUID kpiId, UUID measurementId, String email) {

        Startup startup = getStartup(getUser(email));
        findStartupPilot(pilotId, startup.getId());
        findMeasurement(kpiId, pilotId, measurementId);

        return getHistory(measurementId);
    }

    private void validateCreateRequest(CreateKpiRequest request) {
        if (request.name() == null || request.name().isBlank()
                || request.name().length() > 200) {
            throw badRequest("Enter a KPI name (maximum 200 characters).");
        }

        if (request.description() == null || request.description().isBlank()
                || request.description().length() > 10000) {
            throw badRequest("Enter a KPI description (maximum 10000 characters).");
        }

        if (request.unit() == null || request.unit().isBlank()
                || request.unit().length() > 50) {
            throw badRequest("Enter a KPI unit (maximum 50 characters).");
        }

        if (request.baselineValue() == null || request.targetValue() == null) {
            throw badRequest("Baseline and target values are required.");
        }

        if (request.baselineValue().abs().compareTo(new BigDecimal("99999999999.9999")) > 0
                || request.targetValue().abs().compareTo(new BigDecimal("99999999999.9999")) > 0) {
            throw badRequest("Baseline or target value exceeds the supported range.");
        }

        if (request.direction() == null || request.measurementFrequency() == null) {
            throw badRequest("KPI direction and measurement frequency are required.");
        }

        String direction = request.direction().trim().toUpperCase();
        String frequency = request.measurementFrequency().trim().toUpperCase();

        if (!DIRECTIONS.contains(direction)) {
            throw badRequest("Direction must be HIGHER_IS_BETTER or LOWER_IS_BETTER.");
        }

        if (!FREQUENCIES.contains(frequency)) {
            throw badRequest("Frequency must be WEEKLY, MONTHLY, QUARTERLY or ONE_TIME.");
        }

        int comparison = request.targetValue().compareTo(request.baselineValue());

        if (("HIGHER_IS_BETTER".equals(direction) && comparison <= 0)
                || ("LOWER_IS_BETTER".equals(direction) && comparison >= 0)) {
            throw badRequest("Target value must be greater than baseline for higher-is-better KPIs and lower for lower-is-better KPIs.");
        }
    }

    private KpiResponse toKpiResponse(PilotKpi kpi) {
        List<PilotKpiMeasurement> measurements =
                measurementRepository.findByKpiIdOrderByMeasurementDateDescCreatedAtDesc(
                        kpi.getId());

        long verifiedCount = measurements.stream()
                .filter(item -> "VERIFIED".equals(item.getStatus())).count();

        long pendingCount = measurements.stream()
                .filter(item -> "SUBMITTED".equals(item.getStatus())).count();

        PilotKpiMeasurement latestVerified = measurements.stream()
                .filter(item -> "VERIFIED".equals(item.getStatus()))
                .findFirst().orElse(null);

        BigDecimal actual = latestVerified == null
                ? null : latestVerified.getMeasuredValue();

        BigDecimal achievement = actual == null
                ? BigDecimal.ZERO : calculateAchievement(kpi, actual);

        String status = calculateStatus(kpi, actual, achievement);

        return new KpiResponse(
                kpi.getId(),
                kpi.getPilotProject().getId(),
                kpi.getName(),
                kpi.getDescription(),
                kpi.getUnit(),
                kpi.getBaselineValue(),
                kpi.getTargetValue(),
                kpi.getDirection(),
                kpi.getMeasurementFrequency(),
                kpi.getActive(),
                actual,
                achievement,
                status,
                latestVerified == null ? null : latestVerified.getMeasurementDate(),
                verifiedCount,
                pendingCount,
                kpi.getCreatedAt(),
                kpi.getUpdatedAt());
    }

    private BigDecimal calculateAchievement(PilotKpi kpi, BigDecimal actual) {
        BigDecimal baseline = kpi.getBaselineValue();
        BigDecimal target = kpi.getTargetValue();
        BigDecimal progress;

        if ("HIGHER_IS_BETTER".equals(kpi.getDirection())) {
            progress = actual.subtract(baseline)
                    .multiply(new BigDecimal("100"))
                    .divide(target.subtract(baseline), 2, RoundingMode.HALF_UP);
        } else {
            progress = baseline.subtract(actual)
                    .multiply(new BigDecimal("100"))
                    .divide(baseline.subtract(target), 2, RoundingMode.HALF_UP);
        }

        return progress.max(BigDecimal.ZERO).min(new BigDecimal("100"));
    }

    private String calculateStatus(
            PilotKpi kpi, BigDecimal actual, BigDecimal achievement) {

        if (actual == null) {
            return "AT_RISK";
        }

        boolean targetReached =
                "HIGHER_IS_BETTER".equals(kpi.getDirection())
                        ? actual.compareTo(kpi.getTargetValue()) >= 0
                        : actual.compareTo(kpi.getTargetValue()) <= 0;

        if (targetReached) {
            return "ACHIEVED";
        }

        PilotProject pilot = kpi.getPilotProject();
        LocalDate today = LocalDate.now();

        if (today.isAfter(pilot.getExpectedEndDate())) {
            return "BELOW_TARGET";
        }

        long totalDays = Math.max(1,
                ChronoUnit.DAYS.between(pilot.getStartDate(), pilot.getExpectedEndDate()));
        long elapsedDays = Math.max(0,
                ChronoUnit.DAYS.between(pilot.getStartDate(), today));

        BigDecimal expectedProgress = BigDecimal.valueOf(elapsedDays)
                .multiply(new BigDecimal("100"))
                .divide(BigDecimal.valueOf(totalDays), 2, RoundingMode.HALF_UP);

        return achievement.compareTo(expectedProgress) >= 0
                ? "ON_TRACK" : "AT_RISK";
    }

    private List<MeasurementResponse> getMeasurements(UUID kpiId) {
        return measurementRepository
                .findByKpiIdOrderByMeasurementDateDescCreatedAtDesc(kpiId)
                .stream().map(this::toMeasurementResponse).toList();
    }

    private MeasurementResponse toMeasurementResponse(
            PilotKpiMeasurement item) {
        return new MeasurementResponse(
                item.getId(),
                item.getKpi().getId(),
                item.getMeasuredValue(),
                item.getMeasurementDate(),
                item.getComments(),
                item.getStatus(),
                item.getReviewComments(),
                item.getSubmittedBy().getFullName(),
                item.getReviewedBy() == null
                        ? null : item.getReviewedBy().getFullName(),
                item.getReviewedAt(),
                item.getCreatedAt());
    }

    private void recordHistory(
            PilotKpiMeasurement measurement, User user,
            BigDecimal previousValue, BigDecimal newValue,
            String previousStatus, String newStatus, String comments) {

        PilotKpiMeasurementHistory history =
                new PilotKpiMeasurementHistory();

        history.setMeasurement(measurement);
        history.setChangedBy(user);
        history.setPreviousValue(previousValue);
        history.setNewValue(newValue);
        history.setPreviousStatus(previousStatus);
        history.setNewStatus(newStatus);
        history.setComments(comments);
        history.setCreatedAt(Instant.now());

        historyRepository.save(history);
    }

    private List<MeasurementHistoryResponse> getHistory(UUID measurementId) {
        return historyRepository
                .findByMeasurementIdOrderByCreatedAtDesc(measurementId)
                .stream()
                .map(item -> new MeasurementHistoryResponse(
                        item.getId(),
                        item.getPreviousValue(),
                        item.getNewValue(),
                        item.getPreviousStatus(),
                        item.getNewStatus(),
                        item.getComments(),
                        item.getChangedBy().getFullName(),
                        item.getCreatedAt()))
                .toList();
    }

    private PilotKpi findKpi(UUID kpiId, UUID pilotId) {
        return kpiRepository.findByIdAndPilotProjectId(kpiId, pilotId)
                .orElseThrow(() -> notFound("KPI not found."));
    }

    private PilotKpiMeasurement findMeasurement(
            UUID kpiId, UUID pilotId, UUID measurementId) {
        PilotKpi kpi = findKpi(kpiId, pilotId);
        return measurementRepository.findByIdAndKpiId(measurementId, kpi.getId())
                .orElseThrow(() -> notFound("KPI measurement not found."));
    }

    private PilotProject findGovernmentPilot(UUID pilotId, UUID departmentId) {
        return pilotRepository
                .findByIdAndProposalInvitationMatchingResultProblemDepartmentId(
                        pilotId, departmentId)
                .orElseThrow(() -> notFound("Pilot project not found."));
    }

    private PilotProject findStartupPilot(UUID pilotId, UUID startupId) {
        return pilotRepository
                .findByIdAndProposalInvitationMatchingResultStartupId(
                        pilotId, startupId)
                .orElseThrow(() -> notFound("Pilot project not found."));
    }

    private User getUser(String email) {
        return userService.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "User account not found."));
    }

    private GovernmentDepartment getDepartment(User user) {
        return departmentService.findByUserId(user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN, "Government department profile not found."));
    }

    private Startup getStartup(User user) {
        return startupService.findByUserId(user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN, "Startup profile not found."));
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    private ResponseStatusException notFound(String message) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, message);
    }

    private String clean(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    public record CreateKpiRequest(
            String name,
            String description,
            String unit,
            BigDecimal baselineValue,
            BigDecimal targetValue,
            String direction,
            String measurementFrequency) {}

    public record SubmitMeasurementRequest(
            BigDecimal measuredValue,
            LocalDate measurementDate,
            String comments) {}

    public record ReviewMeasurementRequest(
            String decision,
            String comments) {}

    public record KpiResponse(
            UUID id,
            UUID pilotProjectId,
            String name,
            String description,
            String unit,
            BigDecimal baselineValue,
            BigDecimal targetValue,
            String direction,
            String measurementFrequency,
            Boolean active,
            BigDecimal latestVerifiedValue,
            BigDecimal achievementPercentage,
            String performanceStatus,
            LocalDate latestMeasurementDate,
            long verifiedMeasurementCount,
            long pendingMeasurementCount,
            Instant createdAt,
            Instant updatedAt) {}

    public record MeasurementResponse(
            UUID id,
            UUID kpiId,
            BigDecimal measuredValue,
            LocalDate measurementDate,
            String comments,
            String status,
            String reviewComments,
            String submittedBy,
            String reviewedBy,
            Instant reviewedAt,
            Instant createdAt) {}

    public record MeasurementHistoryResponse(
            UUID id,
            BigDecimal previousValue,
            BigDecimal newValue,
            String previousStatus,
            String newStatus,
            String comments,
            String changedBy,
            Instant createdAt) {}
}