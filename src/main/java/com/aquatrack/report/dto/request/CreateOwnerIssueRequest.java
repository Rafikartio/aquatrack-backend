package com.aquatrack.report.dto.request;

import jakarta.validation.constraints.NotBlank;

public record CreateOwnerIssueRequest(
        Long plantId, // optional — null if not about a specific plant

        @NotBlank(message = "Subject Required")
        String subject,

        @NotBlank(message = "Message Required")
        String message
) {}