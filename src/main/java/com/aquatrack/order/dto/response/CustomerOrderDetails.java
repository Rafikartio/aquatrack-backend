package com.aquatrack.order.dto.response;

import com.aquatrack.common.enums.OrderStatus;
import com.aquatrack.common.enums.PaymentStatus;

import java.time.LocalDateTime;

public record CustomerOrderDetails(
        Long id,
        String plantName,
        String plantImageUrl,
        String areaName,
        String deliveryAddress,
        Integer cans,
        Double pricePerCane,
        Double totalAmount,
        OrderStatus status,
        PaymentStatus paymentStatus,
        LocalDateTime createdAt,
        LocalDateTime deliveredAt
) {}