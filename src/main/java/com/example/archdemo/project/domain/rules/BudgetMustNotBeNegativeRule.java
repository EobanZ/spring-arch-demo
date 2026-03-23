package com.example.archdemo.project.domain.rules;

import com.example.archdemo.shared.BusinessRule;
import com.example.archdemo.shared.Money;

public class BudgetMustNotBeNegativeRule extends BusinessRule {

    private final Money amount;

    public BudgetMustNotBeNegativeRule(Money amount) {
        this.amount = amount;
    }

    @Override
    public boolean isSatisfied() {
        return amount.isPositiveOrZero();
    }

    @Override
    public String message() {
        return "Budget amount must not be negative";
    }
}
