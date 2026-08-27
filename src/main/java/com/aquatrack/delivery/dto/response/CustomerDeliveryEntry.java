package com.aquatrack.delivery.dto.response;

import com.aquatrack.common.enums.DeliveryStatus;

import java.time.LocalDate;

public record CustomerDeliveryEntry(
        Long id,
        LocalDate deliveryDate,
        String plantName,
        String plantImageUrl,
        Integer deliveredCans,
        DeliveryStatus status
) {}