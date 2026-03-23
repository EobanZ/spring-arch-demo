package com.example.archdemo.project.domain;

import com.example.archdemo.shared.Money;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Embedded;
import org.jmolecules.ddd.annotation.ValueObject;

import java.math.BigDecimal;
import java.math.RoundingMode;

@ValueObject
@Embeddable
public class Budget {

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "amount", column = @Column(name = "total_budget_amount")),
            @AttributeOverride(name = "currency", column = @Column(name = "total_budget_currency"))
    })
    private Money totalBudget;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "amount", column = @Column(name = "consumed_amount")),
            @AttributeOverride(name = "currency", column = @Column(name = "consumed_currency"))
    })
    private Money consumed;

    protected Budget() {
        // JPA
    }

    public Budget(Money totalBudget) {
        if (totalBudget == null) {
            throw new IllegalArgumentException("Total budget must not be null");
        }
        this.totalBudget = totalBudget;
        this.consumed = Money.zero(totalBudget.getCurrency());
    }

    public void consume(Money amount) {
        this.consumed = this.consumed.add(amount);
    }

    public Money remaining() {
        return totalBudget.subtract(consumed);
    }

    public boolean isExceeded() {
        return consumed.isGreaterThan(totalBudget);
    }

    public BigDecimal consumedPercentage() {
        if (totalBudget.getAmount().compareTo(BigDecimal.ZERO) == 0) {
            return consumed.getAmount().compareTo(BigDecimal.ZERO) > 0
                    ? new BigDecimal("100")
                    : BigDecimal.ZERO;
        }
        return consumed.getAmount()
                .multiply(new BigDecimal("100"))
                .divide(totalBudget.getAmount(), 2, RoundingMode.HALF_UP);
    }

    public Money totalBudget() {
        return totalBudget;
    }

    public Money consumed() {
        return consumed;
    }
}
