package com.aquatrack.delivery.dto.request;

import com.aquatrack.common.enums.DeliveryStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.time.LocalDate;

public record CreateDeliveryLogRequest(
        @NotNull(message = "Subscription Required")
        Long subscriptionId,

        @NotNull(message = "Delivery Date Required")
        LocalDate deliveryDate,

        @NotNull(message = "Delivered Cans Required")
        @PositiveOrZero(message = "Delivered cans cannot be negative")
        Integer deliveredCans,

        @NotNull(message = "Status Required")
        DeliveryStatus status
) {}