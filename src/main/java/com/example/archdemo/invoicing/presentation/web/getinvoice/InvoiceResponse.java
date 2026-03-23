package com.example.archdemo.invoicing.presentation.web.getinvoice;

import com.example.archdemo.invoicing.application.getinvoice.InvoiceSummary;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record InvoiceResponse(
        UUID id,
        UUID projectId,
        String status,
        BigDecimal totalAmount,
        String currency,
        List<LineItemResponse> lineItems
) {
    public record LineItemResponse(UUID id, String description, BigDecimal amount, String currency) {
    }

    public static InvoiceResponse from(InvoiceSummary summary) {
        var lineItems = summary.lineItems().stream()
                .map(li -> new LineItemResponse(li.id(), li.description(), li.amount(), li.currency()))
                .toList();
        return new InvoiceResponse(
                summary.id(),
                summary.projectId(),
                summary.status(),
                summary.totalAmount(),
                summary.currency(),
                lineItems
        );
    }
}
