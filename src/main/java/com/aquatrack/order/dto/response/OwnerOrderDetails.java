package com.aquatrack.order.dto.response;

import com.aquatrack.common.enums.OrderStatus;
import com.aquatrack.common.enums.PaymentStatus;

import java.time.LocalDateTime;

public record OwnerOrderDetails(
        Long id,
        String customerName,
        String customerPhone,
        String areaName,
        String deliveryAddress,
        String notes,
        Integer cans,
        Double pricePerCane,
        Double totalAmount,
        OrderStatus status,
        PaymentStatus paymentStatus,
        LocalDateTime createdAt,
        LocalDateTime deliveredAt
) {}