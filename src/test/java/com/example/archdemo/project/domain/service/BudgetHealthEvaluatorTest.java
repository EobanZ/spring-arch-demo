package com.example.archdemo.project.domain.service;

import com.example.archdemo.project.domain.Budget;
import com.example.archdemo.shared.Money;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class BudgetHealthEvaluatorTest {

    private final BudgetHealthEvaluator evaluator = new BudgetHealthEvaluator();

    @Test
    void shouldReturnHealthyWhenBelowEightyPercent() {
        var budget = new Budget(Money.of(new BigDecimal("1000"), "CHF"));
        budget.consume(Money.of(new BigDecimal("700"), "CHF"));

        assertThat(evaluator.evaluate(budget)).isEqualTo(BudgetAlertLevel.HEALTHY);
    }

    @Test
    void shouldReturnWarningAtEightyPercent() {
        var budget = new Budget(Money.of(new BigDecimal("1000"), "CHF"));
        budget.consume(Money.of(new BigDecimal("800"), "CHF"));

        assertThat(evaluator.evaluate(budget)).isEqualTo(BudgetAlertLevel.WARNING);
    }

    @Test
    void shouldReturnWarningBetweenEightyAndNinetyPercent() {
        var budget = new Budget(Money.of(new BigDecimal("1000"), "CHF"));
        budget.consume(Money.of(new BigDecimal("850"), "CHF"));

        assertThat(evaluator.evaluate(budget)).isEqualTo(BudgetAlertLevel.WARNING);
    }

    @Test
    void shouldReturnCriticalAtNinetyPercent() {
        var budget = new Budget(Money.of(new BigDecimal("1000"), "CHF"));
        budget.consume(Money.of(new BigDecimal("900"), "CHF"));

        assertThat(evaluator.evaluate(budget)).isEqualTo(BudgetAlertLevel.CRITICAL);
    }

    @Test
    void shouldReturnCriticalBetweenNinetyAndHundredPercent() {
        var budget = new Budget(Money.of(new BigDecimal("1000"), "CHF"));
        budget.consume(Money.of(new BigDecimal("950"), "CHF"));

        assertThat(evaluator.evaluate(budget)).isEqualTo(BudgetAlertLevel.CRITICAL);
    }

    @Test
    void shouldReturnExceededWhenBudgetExceeded() {
        var budget = new Budget(Money.of(new BigDecimal("1000"), "CHF"));
        budget.consume(Money.of(new BigDecimal("1001"), "CHF"));

        assertThat(evaluator.evaluate(budget)).isEqualTo(BudgetAlertLevel.EXCEEDED);
    }
}
