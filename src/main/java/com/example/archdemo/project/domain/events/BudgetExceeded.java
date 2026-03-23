package com.example.archdemo.project.domain.events;

import com.example.archdemo.shared.Money;

import java.util.UUID;

public record BudgetExceeded(UUID projectId, String projectName, Money totalBudget, Money consumed) {
}
