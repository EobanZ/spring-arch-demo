package com.example.archdemo.invoicing.domain.events;

import java.util.UUID;

public record InvoiceCreated(UUID invoiceId, UUID projectId) {
}
