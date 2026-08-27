package com.aquatrack.billing.dto.response;

import java.time.LocalDate;
import java.util.List;

public record BillingWindowResponse(
        LocalDate subscriptionStartDate,
        LocalDate suggestedPeriodStart,
        List<InvoicedRangeResponse> alreadyInvoiced
) {}