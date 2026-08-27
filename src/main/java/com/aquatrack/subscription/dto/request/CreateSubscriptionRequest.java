package com.aquatrack.subscription.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateSubscriptionRequest(

        @NotNull
        Long plantId,

        @NotNull
        Long areaId,

        @NotBlank
        String deliveryAddress,

        @NotNull(message = "Cans Per Day Required")
        @Min(value = 1, message = "At least one cane required")
        Integer cansPerDay


) {}
