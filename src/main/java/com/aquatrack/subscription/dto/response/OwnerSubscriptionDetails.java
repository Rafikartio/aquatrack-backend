package com.aquatrack.subscription.dto.response;

import com.aquatrack.common.enums.SubscriptionStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record OwnerSubscriptionDetails(Long id,
                                       String customerName,
                                       String customerPhone,
                                       String customerEmail,
                                       String plantName,
                                       Integer cansPerDay,
                                       Double pricePerCane,
                                       String areaName,
                                       String deliveryAddress,
                                       SubscriptionStatus status,
                                       LocalDate startDate,
                                       LocalDate endDate,
                                       LocalDateTime createdAt) {
}
