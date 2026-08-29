package com.aquatrack.report.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreatePlantComplaintRequest(
        @NotNull(message = "Plant Required")
        Long plantId,

        @NotBlank(message = "Subject Required")
        String subject,

        @NotBlank(message = "Message Required")
        String message
) {}