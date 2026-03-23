package com.example.archdemo.project.domain;

import com.example.archdemo.shared.Money;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BudgetTest {

    @Test
    void shouldStartWithZeroConsumed() {
        var budget = new Budget(Money.of(new BigDecimal("5000"), "CHF"));
        assertThat(budget.consumed().getAmount()).isEqualByComparingTo("0");
        assertThat(budget.remaining().getAmount()).isEqualByComparingTo("5000");
    }

    @Test
    void shouldConsumeInPlace() {
        var budget = new Budget(Money.of(new BigDecimal("5000"), "CHF"));
        budget.consume(Money.of(new BigDecimal("2000"), "CHF"));

        assertThat(budget.consumed().getAmount()).isEqualByComparingTo("2000");
        assertThat(budget.remaining().getAmount()).isEqualByComparingTo("3000");
        assertThat(budget.isExceeded()).isFalse();
    }

    @Test
    void shouldDetectExceeded() {
        var budget = new Budget(Money.of(new BigDecimal("1000"), "CHF"));
        budget.consume(Money.of(new BigDecimal("1500"), "CHF"));

        assertThat(budget.isExceeded()).isTrue();
    }

    @Test
    void shouldRejectNullTotalBudget() {
        assertThatThrownBy(() -> new Budget(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("null");
    }

    @Test
    void shouldCalculateConsumedPercentage() {
        var budget = new Budget(Money.of(new BigDecimal("1000"), "CHF"));
        budget.consume(Money.of(new BigDecimal("850"), "CHF"));

        assertThat(budget.consumedPercentage()).isEqualByComparingTo("85.00");
    }
}
