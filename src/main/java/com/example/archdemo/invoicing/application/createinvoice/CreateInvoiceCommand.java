package com.example.archdemo.invoicing.application.createinvoice;

import com.example.archdemo.shared.Command;

import java.util.UUID;

public record CreateInvoiceCommand(UUID projectId) implements Command<UUID> {
}
