package com.aquatrack.billing.dto.response;

import com.aquatrack.common.enums.InvoiceStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record InvoiceDetails(
        Long id,
        String invoiceNumber,
        Long subscriptionId,
        String plantName,
        String plantOwnerName,
        String plantOwnerPhone,
        String customerName,
        String areaName,
        String deliveryAddress,
        LocalDate periodStart,
        LocalDate periodEnd,
        Double pricePerCane,
        Integer totalCans,
        Double totalAmount,
        InvoiceStatus status,
        LocalDateTime issuedAt,
        LocalDateTime paidAt,
        List<InvoiceLineItemResponse> lineItems
) {}