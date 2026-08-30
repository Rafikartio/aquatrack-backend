package com.aquatrack.dashboard.dto;

import com.aquatrack.plant.dto.response.AdminPlantSummary;
import com.aquatrack.report.dto.response.ReportSummary;

import java.util.List;

public record AdminDashboardResponse(
        long totalCustomers,
        long totalPlantOwners,
        long totalPlants,
        long activePlants,
        long pendingApprovalPlants,
        long activeSubscriptions,
        double totalInvoiced,
        double totalCollected,
        double totalOutstanding,
        long unpaidInvoiceCount,
        long pendingOrders,
        double totalOrderRevenue,
        long openReports,
        List<AdminPlantSummary> plantsAwaitingApproval,
        List<ReportSummary> recentOpenReports
) {}