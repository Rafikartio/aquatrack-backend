package com.aquatrack.billing.dto.response;

import com.aquatrack.common.enums.DeliveryStatus;

import java.time.LocalDate;

public record InvoiceLineItemResponse(
        LocalDate deliveryDate,
        Integer deliveredCans,
        DeliveryStatus status,
        Double lineAmount
) {}