package com.example.archdemo.project.application.getproject;

import java.math.BigDecimal;
import java.util.UUID;

public record ProjectSummary(
        UUID id,
        String name,
        String client,
        BigDecimal totalBudget,
        BigDecimal consumedBudget,
        BigDecimal remainingBudget,
        String currency,
        boolean budgetExceeded
) {
}
