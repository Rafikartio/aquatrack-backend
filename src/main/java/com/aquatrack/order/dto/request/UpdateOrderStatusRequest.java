package com.aquatrack.order.dto.request;

import com.aquatrack.common.enums.OrderStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateOrderStatusRequest(
        @NotNull(message = "Status Required")
        OrderStatus status
) {}