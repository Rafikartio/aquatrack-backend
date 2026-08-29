package com.aquatrack.report.dto.request;

import com.aquatrack.common.enums.ReportStatus;
import jakarta.validation.constraints.NotNull;

public record ResolveReportRequest(
        @NotNull(message = "Status Required")
        ReportStatus status, // RESOLVED or DISMISSED

        String resolutionNote
) {}