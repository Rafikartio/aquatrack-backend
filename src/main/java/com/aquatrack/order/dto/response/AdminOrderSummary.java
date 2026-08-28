package com.aquatrack.order.dto.response;

import com.aquatrack.common.enums.OrderStatus;
import com.aquatrack.common.enums.PaymentStatus;

import java.time.LocalDateTime;

public record AdminOrderSummary(
        Long id,
        String plantName,
        String customerName,
        String areaName,
        Integer cans,
        Double totalAmount,
        OrderStatus status,
        PaymentStatus paymentStatus,
        LocalDateTime createdAt
) {}