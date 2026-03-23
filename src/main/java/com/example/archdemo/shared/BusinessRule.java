package com.example.archdemo.shared;

public abstract class BusinessRule {

    public abstract boolean isSatisfied();

    public abstract String message();

    public void check() {
        if (!isSatisfied()) {
            throw new BusinessRuleViolationException(message());
        }
    }
}
