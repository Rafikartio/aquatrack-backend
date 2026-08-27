package com.aquatrack.billing.dto.response;

import com.aquatrack.common.enums.InvoiceStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record InvoiceSummary(
        Long id,
        String invoiceNumber,
        Long subscriptionId,
        String plantName,
        String customerName,
        LocalDate periodStart,
        LocalDate periodEnd,
        Integer totalCans,
        Double totalAmount,
        InvoiceStatus status,
        LocalDateTime issuedAt
) {}