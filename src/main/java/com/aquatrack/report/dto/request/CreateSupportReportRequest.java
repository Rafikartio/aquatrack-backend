package com.aquatrack.report.dto.request;

import jakarta.validation.constraints.NotBlank;

public record CreateSupportReportRequest(
        @NotBlank(message = "Name Required")
        String reporterName,

        @NotBlank(message = "Contact Required")
        String reporterContact,

        @NotBlank(message = "Subject Required")
        String subject,

        @NotBlank(message = "Message Required")
        String message
) {}