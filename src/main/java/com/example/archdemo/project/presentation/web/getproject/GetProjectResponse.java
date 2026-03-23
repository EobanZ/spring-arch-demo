package com.example.archdemo.project.presentation.web.getproject;

import com.example.archdemo.project.application.getproject.ProjectSummary;

import java.math.BigDecimal;
import java.util.UUID;

public record GetProjectResponse(
        UUID id,
        String name,
        String client,
        BigDecimal totalBudget,
        BigDecimal consumedBudget,
        BigDecimal remainingBudget,
        String currency,
        boolean budgetExceeded
) {
    public static GetProjectResponse from(ProjectSummary summary) {
        return new GetProjectResponse(
                summary.id(),
                summary.name(),
                summary.client(),
                summary.totalBudget(),
                summary.consumedBudget(),
                summary.remainingBudget(),
                summary.currency(),
                summary.budgetExceeded()
        );
    }
}
