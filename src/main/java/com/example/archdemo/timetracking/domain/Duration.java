package com.example.archdemo.timetracking.domain;

import jakarta.persistence.Embeddable;
import org.jmolecules.ddd.annotation.ValueObject;

import java.math.BigDecimal;

@ValueObject
@Embeddable
public class Duration {

    private BigDecimal hours;

    protected Duration() {
        // JPA
    }

    public Duration(BigDecimal hours) {
        if (hours == null || hours.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Duration must be greater than 0");
        }
        if (hours.compareTo(new BigDecimal("24")) > 0) {
            throw new IllegalArgumentException("Duration must not exceed 24 hours");
        }
        this.hours = hours;
    }

    public BigDecimal getHours() {
        return hours;
    }

    @Override
    public String toString() {
        return hours + "h";
    }
}
