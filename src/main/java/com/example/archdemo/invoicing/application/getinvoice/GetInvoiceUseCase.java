package com.example.archdemo.invoicing.application.getinvoice;

import com.example.archdemo.invoicing.application.port.InvoiceRepository;
import com.example.archdemo.invoicing.domain.Invoice;
import com.example.archdemo.shared.UseCase;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class GetInvoiceUseCase implements UseCase<GetInvoiceQuery, InvoiceSummary> {

    private final InvoiceRepository invoiceRepository;

    GetInvoiceUseCase(InvoiceRepository invoiceRepository) {
        this.invoiceRepository = invoiceRepository;
    }

    @Transactional(readOnly = true)
    @Override
    public InvoiceSummary execute(GetInvoiceQuery query) {
        var invoice = invoiceRepository.findById(query.invoiceId())
                .orElseThrow(() -> new IllegalArgumentException("Invoice not found: " + query.invoiceId()));

        return toSummary(invoice);
    }

    private InvoiceSummary toSummary(Invoice invoice) {
        var total = invoice.total();
        var lineItems = invoice.getLineItems().stream()
                .map(li -> new InvoiceSummary.LineItemSummary(
                        li.getId(),
                        li.getDescription(),
                        li.getAmount().getAmount(),
                        li.getAmount().getCurrency()
                ))
                .toList();

        return new InvoiceSummary(
                invoice.getId(),
                invoice.getProjectId(),
                invoice.getStatus().name(),
                total.getAmount(),
                total.getCurrency(),
                lineItems
        );
    }
}
