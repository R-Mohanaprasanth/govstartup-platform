package com.project.platform.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import com.project.platform.service.PilotKpiService;
import com.project.platform.service.PilotKpiService.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/government/pilots/{pilotId}/kpis")
@PreAuthorize("hasRole('GOVERNMENT')")
public class GovernmentKpiController {

    private final PilotKpiService kpiService;

    public GovernmentKpiController(PilotKpiService kpiService) {
        this.kpiService = kpiService;
    }

    @PostMapping
    public ResponseEntity<KpiResponse> createKpi(
            @PathVariable UUID pilotId,
            @RequestBody @Valid CreateKpiRequest request,
            @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                kpiService.createKpi(pilotId, request, principal.getUsername()));
    }

    @GetMapping
    public ResponseEntity<List<KpiResponse>> getKpis(
            @PathVariable UUID pilotId,
            @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(
                kpiService.getGovernmentKpis(pilotId, principal.getUsername()));
    }

    @GetMapping("/{kpiId}/measurements")
    public ResponseEntity<List<MeasurementResponse>> getMeasurements(
            @PathVariable UUID pilotId,
            @PathVariable UUID kpiId,
            @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(kpiService.getGovernmentMeasurements(
                pilotId, kpiId, principal.getUsername()));
    }

    @PatchMapping("/{kpiId}/measurements/{measurementId}/review")
    public ResponseEntity<MeasurementResponse> reviewMeasurement(
            @PathVariable UUID pilotId,
            @PathVariable UUID kpiId,
            @PathVariable UUID measurementId,
            @RequestBody @Valid ReviewMeasurementRequest request,
            @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(kpiService.reviewMeasurement(
                pilotId, kpiId, measurementId, request, principal.getUsername()));
    }

    @GetMapping("/{kpiId}/measurements/{measurementId}/history")
    public ResponseEntity<List<MeasurementHistoryResponse>> getHistory(
            @PathVariable UUID pilotId,
            @PathVariable UUID kpiId,
            @PathVariable UUID measurementId,
            @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(kpiService.getGovernmentHistory(
                pilotId, kpiId, measurementId, principal.getUsername()));
    }
}