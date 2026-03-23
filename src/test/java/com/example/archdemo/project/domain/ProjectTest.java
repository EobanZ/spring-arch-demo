package com.example.archdemo.project.domain;

import com.example.archdemo.project.domain.events.BudgetExceeded;
import com.example.archdemo.project.domain.events.ProjectCreated;
import com.example.archdemo.shared.BusinessRuleViolationException;
import com.example.archdemo.shared.Money;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProjectTest {

    @Test
    void shouldCreateProjectWithBudget() {
        var budget = new Budget(Money.of(new BigDecimal("10000"), "CHF"));
        var project = Project.create("Office Tower", "ACME Corp", budget);

        assertThat(project.getName()).isEqualTo("Office Tower");
        assertThat(project.getClient()).isEqualTo("ACME Corp");
        assertThat(project.getBudget().totalBudget().getAmount()).isEqualByComparingTo("10000");
    }

    @Test
    void shouldRegisterProjectCreatedEvent() {
        var budget = new Budget(Money.of(new BigDecimal("5000"), "CHF"));
        var project = Project.create("Bridge Design", "City Council", budget);

        var events = project.domainEvents();
        assertThat(events).hasSize(1);
        assertThat(events.iterator().next()).isInstanceOf(ProjectCreated.class);

        var event = (ProjectCreated) events.iterator().next();
        assertThat(event.projectId()).isEqualTo(project.getId());
        assertThat(event.projectName()).isEqualTo("Bridge Design");
    }

    @Test
    void shouldRejectNegativeBudget() {
        var budget = new Budget(Money.of(new BigDecimal("-100"), "CHF"));
        assertThatThrownBy(() -> Project.create("Bad Project", "Client", budget))
                .isInstanceOf(BusinessRuleViolationException.class)
                .hasMessageContaining("Budget amount must not be negative");
    }

    @Test
    void shouldConsumeBudget() {
        var budget = new Budget(Money.of(new BigDecimal("10000"), "CHF"));
        var project = Project.create("Test", "Client", budget);
        project.clearDomainEvents();

        project.consumeBudget(Money.of(new BigDecimal("3000"), "CHF"));

        assertThat(project.getBudget().consumed().getAmount()).isEqualByComparingTo("3000");
        assertThat(project.getBudget().remaining().getAmount()).isEqualByComparingTo("7000");
        assertThat(project.getBudget().isExceeded()).isFalse();
    }

    @Test
    void shouldRaiseBudgetExceededEvent() {
        var budget = new Budget(Money.of(new BigDecimal("1000"), "CHF"));
        var project = Project.create("Test", "Client", budget);
        project.clearDomainEvents();

        project.consumeBudget(Money.of(new BigDecimal("1500"), "CHF"));

        assertThat(project.getBudget().isExceeded()).isTrue();
        var events = project.domainEvents();
        assertThat(events).hasSize(1);
        assertThat(events.iterator().next()).isInstanceOf(BudgetExceeded.class);
    }
}
