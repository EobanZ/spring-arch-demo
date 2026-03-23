package com.example.archdemo.invoicing.domain;

import com.example.archdemo.invoicing.domain.events.InvoiceCreated;
import com.example.archdemo.invoicing.domain.rules.InvoiceMustBeDraftRule;
import com.example.archdemo.shared.BaseEntity;
import com.example.archdemo.shared.Money;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import org.jmolecules.ddd.annotation.AggregateRoot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@AggregateRoot
@Entity
@Table(name = "invoices")
public class Invoice extends BaseEntity {

    private UUID projectId;

    @Enumerated(EnumType.STRING)
    private InvoiceStatus status;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "invoice_id")
    private List<InvoiceLineItem> lineItems = new ArrayList<>();

    protected Invoice() {
        // JPA
    }

    private Invoice(UUID projectId) {
        this.projectId = projectId;
        this.status = InvoiceStatus.DRAFT;
    }

    public static Invoice create(UUID projectId) {
        var invoice = new Invoice(projectId);
        invoice.registerEvent(new InvoiceCreated(invoice.getId(), projectId));
        return invoice;
    }

    public void addLineItem(InvoiceLineItem item) {
        checkRule(new InvoiceMustBeDraftRule(this.status));
        this.lineItems.add(item);
    }

    public Money total() {
        if (lineItems.isEmpty()) {
            return Money.zero("CHF");
        }
        return lineItems.stream()
                .map(InvoiceLineItem::getAmount)
                .reduce(Money::add)
                .orElse(Money.zero("CHF"));
    }

    public void markSent() {
        checkRule(new InvoiceMustBeDraftRule(this.status));
        this.status = InvoiceStatus.SENT;
    }

    public UUID getProjectId() {
        return projectId;
    }

    public InvoiceStatus getStatus() {
        return status;
    }

    public List<InvoiceLineItem> getLineItems() {
        return Collections.unmodifiableList(lineItems);
    }
}
