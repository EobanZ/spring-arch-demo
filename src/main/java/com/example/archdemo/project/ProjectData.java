package com.example.archdemo.project;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Facade-owned output model for the project module's public API.
 */
public record ProjectData(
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
