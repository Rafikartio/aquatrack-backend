package com.aquatrack.subscription.dto.response;

import com.aquatrack.common.enums.SubscriptionStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record CustomerSubscriptionDetails(Long id,
                                          Long plantId,
                                          String plantName,
                                          String plantImageUrl,
                                          Integer cansPerDay,
                                          Double pricePerCane,
                                          String areaName,
                                          String deliveryAddress,
                                          SubscriptionStatus status,
                                          LocalDate startDate,
                                          LocalDateTime createdAt) {
}
