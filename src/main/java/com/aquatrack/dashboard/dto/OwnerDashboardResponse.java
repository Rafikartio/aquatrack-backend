package com.aquatrack.dashboard.dto;

import java.util.List;

public record OwnerDashboardResponse(
        long totalPlants,
        long activePlants,
        long pendingApprovalPlants,
        long activeSubscriptions,
        double totalInvoiced,
        double totalOutstanding,
        long unpaidInvoiceCount,
        long pendingOrders,
        double totalOrderRevenue,
        long openComplaints,
        List<PlantPerformanceSummary> plantBreakdown
) {}