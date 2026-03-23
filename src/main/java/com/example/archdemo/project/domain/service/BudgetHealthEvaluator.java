package com.example.archdemo.project.domain.service;

import com.example.archdemo.project.domain.Budget;

import java.math.BigDecimal;

/**
 * Domain service evaluating the health of a project's budget.
 * Threshold policy: WARNING ≥ 80%, CRITICAL ≥ 90%, EXCEEDED = budget exceeded.
 */
@org.jmolecules.ddd.annotation.Service
@org.springframework.stereotype.Service
public class BudgetHealthEvaluator {

    public BudgetAlertLevel evaluate(Budget budget) {
        if (budget.isExceeded()) {
            return BudgetAlertLevel.EXCEEDED;
        }
        var percentage = budget.consumedPercentage();
        if (percentage.compareTo(new BigDecimal("90")) >= 0) {
            return BudgetAlertLevel.CRITICAL;
        }
        if (percentage.compareTo(new BigDecimal("80")) >= 0) {
            return BudgetAlertLevel.WARNING;
        }
        return BudgetAlertLevel.HEALTHY;
    }
}
