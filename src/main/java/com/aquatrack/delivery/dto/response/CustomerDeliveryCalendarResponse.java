package com.aquatrack.delivery.dto.response;

import java.util.List;

public record CustomerDeliveryCalendarResponse(
        int year,
        int month,
        List<CustomerDeliveryCalendarDay> days
) {}