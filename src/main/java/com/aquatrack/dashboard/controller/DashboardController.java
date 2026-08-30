package com.aquatrack.dashboard.controller;

import com.aquatrack.dashboard.dto.AdminDashboardResponse;
import com.aquatrack.dashboard.dto.OwnerDashboardResponse;
import com.aquatrack.dashboard.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AdminDashboardResponse> adminDashboard() {
        return ResponseEntity.ok(dashboardService.getAdminDashboard());
    }

    @GetMapping("/owner")
    @PreAuthorize("hasRole('PLANT_OWNER')")
    public ResponseEntity<OwnerDashboardResponse> ownerDashboard() {
        return ResponseEntity.ok(dashboardService.getOwnerDashboard());
    }
}