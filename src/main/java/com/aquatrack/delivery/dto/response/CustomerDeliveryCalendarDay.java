package com.aquatrack.delivery.dto.response;

import java.time.LocalDate;
import java.util.List;

public record CustomerDeliveryCalendarDay(
        LocalDate date,
        List<CustomerDeliveryEntry> deliveries
) {}