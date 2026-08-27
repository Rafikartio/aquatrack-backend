package com.aquatrack.delivery.dto.response;

import com.aquatrack.common.enums.DeliveryStatus;

import java.time.LocalDate;

public record DeliveryMarkPrefillResponse(
        Long subscriptionId,
        Long existingLogId,
        String plantName,
        String customerName,
        String areaName,
        String deliveryAddress,
        LocalDate deliveryDate,
        Integer suggestedCans,
        Integer currentDeliveredCans,
        DeliveryStatus currentStatus
) {}