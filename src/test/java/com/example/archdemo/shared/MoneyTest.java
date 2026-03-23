package com.example.archdemo.shared;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MoneyTest {

    @Test
    void shouldCreateMoney() {
        var money = Money.of(new BigDecimal("100.50"), "CHF");
        assertThat(money.getAmount()).isEqualByComparingTo("100.50");
        assertThat(money.getCurrency()).isEqualTo("CHF");
    }

    @Test
    void shouldAddMoney() {
        var a = Money.of(new BigDecimal("100"), "CHF");
        var b = Money.of(new BigDecimal("50"), "CHF");
        var result = a.add(b);
        assertThat(result.getAmount()).isEqualByComparingTo("150.00");
    }

    @Test
    void shouldSubtractMoney() {
        var a = Money.of(new BigDecimal("100"), "CHF");
        var b = Money.of(new BigDecimal("30"), "CHF");
        var result = a.subtract(b);
        assertThat(result.getAmount()).isEqualByComparingTo("70.00");
    }

    @Test
    void shouldRejectDifferentCurrencies() {
        var chf = Money.of(new BigDecimal("100"), "CHF");
        var eur = Money.of(new BigDecimal("100"), "EUR");
        assertThatThrownBy(() -> chf.add(eur))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldDetectNegative() {
        var negative = Money.of(new BigDecimal("-10"), "CHF");
        assertThat(negative.isNegative()).isTrue();
        assertThat(negative.isPositiveOrZero()).isFalse();
    }

    @Test
    void shouldRejectNullAmount() {
        assertThatThrownBy(() -> Money.of(null, "CHF"))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void shouldRejectNullCurrency() {
        assertThatThrownBy(() -> Money.of(BigDecimal.TEN, null))
                .isInstanceOf(NullPointerException.class);
    }
}
