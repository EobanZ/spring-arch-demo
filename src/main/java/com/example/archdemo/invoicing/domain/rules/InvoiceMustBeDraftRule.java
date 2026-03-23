package com.example.archdemo.invoicing.domain.rules;

import com.example.archdemo.invoicing.domain.InvoiceStatus;
import com.example.archdemo.shared.BusinessRule;

public class InvoiceMustBeDraftRule extends BusinessRule {

    private final InvoiceStatus status;

    public InvoiceMustBeDraftRule(InvoiceStatus status) {
        this.status = status;
    }

    @Override
    public boolean isSatisfied() {
        return status == InvoiceStatus.DRAFT;
    }

    @Override
    public String message() {
        return "Invoice must be in DRAFT status, but was " + status;
    }
}
