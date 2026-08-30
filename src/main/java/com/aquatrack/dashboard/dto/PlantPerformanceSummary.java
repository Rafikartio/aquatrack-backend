package com.aquatrack.dashboard.dto;

import com.aquatrack.common.enums.PlantStatus;

public record PlantPerformanceSummary(
        Long plantId,
        String plantName,
        PlantStatus status,
        long activeSubscriptions,
        long pendingOrders,
        long openComplaints
) {}