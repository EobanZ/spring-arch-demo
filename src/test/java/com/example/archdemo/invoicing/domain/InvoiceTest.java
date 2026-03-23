package com.example.archdemo.invoicing.domain;

import com.example.archdemo.invoicing.domain.events.InvoiceCreated;
import com.example.archdemo.shared.BusinessRuleViolationException;
import com.example.archdemo.shared.Money;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InvoiceTest {

    @Test
    void shouldCreateDraftInvoice() {
        var projectId = UUID.randomUUID();
        var invoice = Invoice.create(projectId);

        assertThat(invoice.getProjectId()).isEqualTo(projectId);
        assertThat(invoice.getStatus()).isEqualTo(InvoiceStatus.DRAFT);
        assertThat(invoice.getLineItems()).isEmpty();
    }

    @Test
    void shouldRegisterInvoiceCreatedEvent() {
        var invoice = Invoice.create(UUID.randomUUID());
        var events = invoice.domainEvents();
        assertThat(events).hasSize(1);
        assertThat(events.iterator().next()).isInstanceOf(InvoiceCreated.class);
    }

    @Test
    void shouldAddLineItemToDraft() {
        var invoice = Invoice.create(UUID.randomUUID());
        var item = new InvoiceLineItem("Design work", Money.of(new BigDecimal("1200"), "CHF"), UUID.randomUUID());

        invoice.addLineItem(item);

        assertThat(invoice.getLineItems()).hasSize(1);
        assertThat(invoice.total().getAmount()).isEqualByComparingTo("1200.00");
    }

    @Test
    void shouldCalculateTotalFromMultipleLineItems() {
        var invoice = Invoice.create(UUID.randomUUID());
        invoice.addLineItem(new InvoiceLineItem("Item 1", Money.of(new BigDecimal("500"), "CHF"), UUID.randomUUID()));
        invoice.addLineItem(new InvoiceLineItem("Item 2", Money.of(new BigDecimal("300"), "CHF"), UUID.randomUUID()));

        assertThat(invoice.total().getAmount()).isEqualByComparingTo("800.00");
    }

    @Test
    void shouldTransitionToSent() {
        var invoice = Invoice.create(UUID.randomUUID());
        invoice.markSent();
        assertThat(invoice.getStatus()).isEqualTo(InvoiceStatus.SENT);
    }

    @Test
    void shouldRejectAddLineItemWhenSent() {
        var invoice = Invoice.create(UUID.randomUUID());
        invoice.markSent();

        var item = new InvoiceLineItem("Late item", Money.of(new BigDecimal("100"), "CHF"), UUID.randomUUID());
        assertThatThrownBy(() -> invoice.addLineItem(item))
                .isInstanceOf(BusinessRuleViolationException.class)
                .hasMessageContaining("DRAFT");
    }

    @Test
    void shouldRejectMarkSentWhenAlreadySent() {
        var invoice = Invoice.create(UUID.randomUUID());
        invoice.markSent();

        assertThatThrownBy(() -> invoice.markSent())
                .isInstanceOf(BusinessRuleViolationException.class)
                .hasMessageContaining("DRAFT");
    }
}
