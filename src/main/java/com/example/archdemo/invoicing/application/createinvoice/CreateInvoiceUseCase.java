package com.example.archdemo.invoicing.application.createinvoice;

import com.example.archdemo.invoicing.application.port.InvoiceRepository;
import com.example.archdemo.invoicing.domain.Invoice;
import com.example.archdemo.shared.UseCase;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
public class CreateInvoiceUseCase implements UseCase<CreateInvoiceCommand, UUID> {

    private final InvoiceRepository invoiceRepository;

    CreateInvoiceUseCase(InvoiceRepository invoiceRepository) {
        this.invoiceRepository = invoiceRepository;
    }

    @Transactional
    @Override
    public UUID execute(CreateInvoiceCommand command) {
        var invoice = Invoice.create(command.projectId());
        invoiceRepository.save(invoice);
        return invoice.getId();
    }
}
