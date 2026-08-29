package com.aquatrack.report.dto.response;

import com.aquatrack.common.enums.ReportCategory;
import com.aquatrack.common.enums.ReportStatus;

import java.time.LocalDateTime;

public record ReportDetails(
        Long id,
        ReportCategory category,
        String subject,
        String message,
        String plantName,
        String reporterName,
        String reporterContact, // real phone, or the anonymous contact given
        ReportStatus status,
        LocalDateTime createdAt,
        LocalDateTime resolvedAt,
        String resolutionNote
) {}