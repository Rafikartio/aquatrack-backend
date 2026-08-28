package com.aquatrack.order.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateOrderRequest(
        @NotNull(message = "Plant Required")
        Long plantId,

        @NotNull(message = "Area Required")
        Long areaId,

        @NotNull(message = "Cans Required")
        @Positive(message = "Cans must be at least 1")
        Integer cans,

        @NotBlank(message = "Delivery Address Required")
        String deliveryAddress,

        String notes
) {}