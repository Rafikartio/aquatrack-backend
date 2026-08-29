package com.aquatrack.report.dto.response;

import com.aquatrack.common.enums.ReportCategory;
import com.aquatrack.common.enums.ReportStatus;

import java.time.LocalDateTime;

public record ReportSummary(
        Long id,
        ReportCategory category,
        String subject,
        String plantName,      // null for SUPPORT_REQUEST and plant-less OWNER_ISSUE
        String reporterName,   // real username, or the anonymous name given
        ReportStatus status,
        LocalDateTime createdAt
) {}