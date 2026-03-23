package com.example.archdemo.invoicing.domain;

import com.example.archdemo.shared.Money;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "invoice_line_items")
public class InvoiceLineItem {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String description;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "amount", column = @Column(name = "line_amount")),
            @AttributeOverride(name = "currency", column = @Column(name = "line_currency"))
    })
    private Money amount;

    private UUID timeEntryId;

    protected InvoiceLineItem() {
        // JPA
    }

    public InvoiceLineItem(String description, Money amount, UUID timeEntryId) {
        this.description = description;
        this.amount = amount;
        this.timeEntryId = timeEntryId;
    }

    public UUID getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }

    public Money getAmount() {
        return amount;
    }

    public UUID getTimeEntryId() {
        return timeEntryId;
    }
}
