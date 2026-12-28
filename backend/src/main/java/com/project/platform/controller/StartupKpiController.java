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
@RequestMapping("/api/startup/pilots/{pilotId}/kpis")
@PreAuthorize("hasRole('STARTUP')")
public class StartupKpiController {

    private final PilotKpiService kpiService;

    public StartupKpiController(PilotKpiService kpiService) {
        this.kpiService = kpiService;
    }

    @GetMapping
    public ResponseEntity<List<KpiResponse>> getKpis(
            @PathVariable UUID pilotId,
            @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(
                kpiService.getStartupKpis(pilotId, principal.getUsername()));
    }

    @PostMapping("/{kpiId}/measurements")
    public ResponseEntity<MeasurementResponse> submitMeasurement(
            @PathVariable UUID pilotId,
            @PathVariable UUID kpiId,
            @RequestBody @Valid SubmitMeasurementRequest request,
            @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                kpiService.submitMeasurement(
                        pilotId, kpiId, request, principal.getUsername()));
    }

    @GetMapping("/{kpiId}/measurements")
    public ResponseEntity<List<MeasurementResponse>> getMeasurements(
            @PathVariable UUID pilotId,
            @PathVariable UUID kpiId,
            @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(kpiService.getStartupMeasurements(
                pilotId, kpiId, principal.getUsername()));
    }

    @GetMapping("/{kpiId}/measurements/{measurementId}/history")
    public ResponseEntity<List<MeasurementHistoryResponse>> getHistory(
            @PathVariable UUID pilotId,
            @PathVariable UUID kpiId,
            @PathVariable UUID measurementId,
            @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(kpiService.getStartupHistory(
                pilotId, kpiId, measurementId, principal.getUsername()));
    }
}