package com.aquatrack.billing.dto.response;

import java.time.LocalDate;

public record InvoicedRangeResponse(
        String invoiceNumber,
        LocalDate periodStart,
        LocalDate periodEnd
) {}