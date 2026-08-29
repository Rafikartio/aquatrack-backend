package com.aquatrack.report.controller;

import com.aquatrack.common.dto.PageResponse;
import com.aquatrack.common.enums.ReportCategory;
import com.aquatrack.common.enums.ReportStatus;
import com.aquatrack.report.dto.request.*;
import com.aquatrack.report.dto.response.ReportDetails;
import com.aquatrack.report.dto.response.ReportSummary;
import com.aquatrack.report.service.ReportService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    // Public — no auth. The "can't log in" / general complaint path.
    @PostMapping("/support")
    public ResponseEntity<ReportDetails> createSupportReport(@Valid @RequestBody CreateSupportReportRequest request) {
        log.info("Received anonymous support report");
        return ResponseEntity.status(HttpStatus.CREATED).body(reportService.createSupportReport(request));
    }

    @PostMapping("/plant-complaint")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ReportDetails> createPlantComplaint(@Valid @RequestBody CreatePlantComplaintRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(reportService.createPlantComplaint(request));
    }

    @PostMapping("/owner-issue")
    @PreAuthorize("hasRole('PLANT_OWNER')")
    public ResponseEntity<ReportDetails> createOwnerIssue(@Valid @RequestBody CreateOwnerIssueRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(reportService.createOwnerIssue(request));
    }

    @GetMapping("/me")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'PLANT_OWNER')")
    public ResponseEntity<PageResponse<ReportSummary>> myReports(@PageableDefault Pageable pageable) {
        return ResponseEntity.ok(reportService.getMyReports(pageable));
    }

    @GetMapping("/me/{id}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'PLANT_OWNER')")
    public ResponseEntity<ReportDetails> myReportDetails(@PathVariable Long id) {
        return ResponseEntity.ok(reportService.getMyReportDetails(id));
    }

    @GetMapping("/owner")
    @PreAuthorize("hasRole('PLANT_OWNER')")
    public ResponseEntity<PageResponse<ReportSummary>> ownerReports(
            @PageableDefault Pageable pageable,
            @RequestParam(required = false) Long plantId,
            @RequestParam(required = false) ReportStatus status) {
        return ResponseEntity.ok(reportService.getOwnerReports(plantId, status, pageable));
    }

    @GetMapping("/owner/{id}")
    @PreAuthorize("hasRole('PLANT_OWNER')")
    public ResponseEntity<ReportDetails> ownerReportDetails(@PathVariable Long id) {
        return ResponseEntity.ok(reportService.getOwnerReportDetails(id));
    }

    @PatchMapping("/owner/{id}/resolve")
    @PreAuthorize("hasRole('PLANT_OWNER')")
    public ResponseEntity<Void> resolveAsOwner(@PathVariable Long id, @Valid @RequestBody ResolveReportRequest request) {
        reportService.resolveAsOwner(id, request);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PageResponse<ReportSummary>> adminReports(
            @PageableDefault Pageable pageable,
            @RequestParam(required = false) ReportCategory category,
            @RequestParam(required = false) ReportStatus status) {
        return ResponseEntity.ok(reportService.getAdminReports(category, status, pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ReportDetails> adminReportDetails(@PathVariable Long id) {
        return ResponseEntity.ok(reportService.getAdminReportDetails(id));
    }

    @PatchMapping("/{id}/resolve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> resolveAsAdmin(@PathVariable Long id, @Valid @RequestBody ResolveReportRequest request) {
        reportService.resolveAsAdmin(id, request);
        return ResponseEntity.noContent().build();
    }
}