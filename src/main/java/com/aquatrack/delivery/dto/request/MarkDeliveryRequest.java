package com.aquatrack.delivery.dto.request;

import com.aquatrack.common.enums.DeliveryStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record MarkDeliveryRequest(
        @NotNull(message = "Delivered Cans Required")
        @PositiveOrZero(message = "Delivered cans cannot be negative")
        Integer deliveredCans,

        @NotNull(message = "Status Required")
        DeliveryStatus status) {}