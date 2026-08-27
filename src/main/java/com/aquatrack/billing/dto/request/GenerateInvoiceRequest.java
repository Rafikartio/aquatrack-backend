package com.aquatrack.billing.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

import java.time.LocalDate;

public record GenerateInvoiceRequest(
        @NotNull(message = "Subscription Required")
        Long subscriptionId,

        @NotNull(message = "Period Start Required")
        LocalDate periodStart,

        @NotNull(message = "Period End Required")
        @PastOrPresent(message = "Period end cannot be in the future")
        LocalDate periodEnd
) {}