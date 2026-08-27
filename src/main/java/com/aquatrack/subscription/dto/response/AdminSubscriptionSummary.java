package com.aquatrack.subscription.dto.response;

import com.aquatrack.common.enums.SubscriptionStatus;

import java.time.LocalDate;

public record AdminSubscriptionSummary(Long id,
                                       Long customerId,
                                       String customerName,
                                       Long plantId,
                                       String plantName,
                                       String plantImageUrl,
                                       Integer cansPerDay,
                                       Double pricePerCane,
                                       String areaName,
                                       SubscriptionStatus status,
                                       LocalDate startDate) {}
