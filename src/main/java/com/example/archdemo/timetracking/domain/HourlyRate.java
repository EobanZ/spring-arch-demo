package com.example.archdemo.timetracking.domain;

import com.example.archdemo.shared.Money;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Embedded;
import org.jmolecules.ddd.annotation.ValueObject;

import java.math.BigDecimal;

@ValueObject
@Embeddable
public class HourlyRate {

    @Embedded
    private Money rate;

    protected HourlyRate() {
        // JPA
    }

    public HourlyRate(BigDecimal amount, String currency) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Hourly rate must be positive");
        }
        this.rate = Money.of(amount, currency);
    }

    public Money calculateCost(Duration duration) {
        return rate.multiply(duration.getHours());
    }

    public Money getRate() {
        return rate;
    }
}
