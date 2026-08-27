package com.aquatrack.delivery.dto.response;

import com.aquatrack.common.enums.DeliveryStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record OwnerDeliveryLogSummary(
        Long id,
        Long subscriptionId,
        String customerName,
        String areaName,
        LocalDate deliveryDate,
        Integer deliveredCans,
        DeliveryStatus status,
        LocalDateTime markedAt
) {}