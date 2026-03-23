package com.example.archdemo.reporting.getprojectbudgetreport;

import java.math.BigDecimal;
import java.util.UUID;

record ProjectBudgetReportDto(
        UUID projectId,
        String projectName,
        String client,
        BigDecimal totalBudget,
        BigDecimal consumed,
        BigDecimal remaining,
        String currency,
        boolean exceeded,
        BigDecimal utilizationPercent
) {
}
