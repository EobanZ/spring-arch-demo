package com.example.archdemo.invoicing.application.getinvoice;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record InvoiceSummary(
        UUID id,
        UUID projectId,
        String status,
        BigDecimal totalAmount,
        String currency,
        List<LineItemSummary> lineItems
) {
    public record LineItemSummary(UUID id, String description, BigDecimal amount, String currency) {
    }
}
