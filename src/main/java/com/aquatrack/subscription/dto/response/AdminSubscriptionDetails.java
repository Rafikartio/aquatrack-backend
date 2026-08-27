package com.aquatrack.subscription.dto.response;

import com.aquatrack.common.enums.SubscriptionStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record AdminSubscriptionDetails(Long id,
                                       Long customerId,
                                       String customerName,
                                       String customerPhone,
                                       Long plantId,
                                       String plantName,
                                       String plantImageUrl,
                                       Integer cansPerDay,
                                       Double pricePerCane,
                                       String areaName,
                                       String deliveryAddress,
                                       SubscriptionStatus status,
                                       LocalDate startDate,
                                       LocalDate endDate,
                                       LocalDateTime createdAt) {}
