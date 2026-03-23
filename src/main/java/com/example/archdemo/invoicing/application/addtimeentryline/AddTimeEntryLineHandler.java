package com.example.archdemo.invoicing.application.addtimeentryline;

import com.example.archdemo.invoicing.application.port.InvoiceRepository;
import com.example.archdemo.invoicing.domain.InvoiceLineItem;
import com.example.archdemo.invoicing.domain.InvoiceStatus;
import com.example.archdemo.shared.Money;
import com.example.archdemo.timetracking.TimeEntryLoggedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

@Component
class AddTimeEntryLineHandler {

    private static final Logger log = LoggerFactory.getLogger(AddTimeEntryLineHandler.class);

    private final InvoiceRepository invoiceRepository;

    AddTimeEntryLineHandler(InvoiceRepository invoiceRepository) {
        this.invoiceRepository = invoiceRepository;
    }

    @ApplicationModuleListener
    void on(TimeEntryLoggedEvent event) {
        var drafts = invoiceRepository.findByProjectIdAndStatus(event.projectId(), InvoiceStatus.DRAFT);

        if (drafts.isEmpty()) {
            log.info("No draft invoice for project {}, skipping line item", event.projectId());
            return;
        }

        var invoice = drafts.getFirst();
        var lineItem = new InvoiceLineItem(
                "Time entry by " + event.employeeName(),
                Money.of(event.costAmount(), event.costCurrency()),
                event.timeEntryId()
        );
        invoice.addLineItem(lineItem);
        invoiceRepository.save(invoice);
    }
}
