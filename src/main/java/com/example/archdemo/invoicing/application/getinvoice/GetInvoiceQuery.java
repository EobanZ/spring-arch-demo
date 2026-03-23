package com.example.archdemo.invoicing.application.getinvoice;

import com.example.archdemo.shared.Query;

import java.util.UUID;

public record GetInvoiceQuery(UUID invoiceId) implements Query<InvoiceSummary> {
}
