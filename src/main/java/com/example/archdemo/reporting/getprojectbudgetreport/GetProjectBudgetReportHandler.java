package com.example.archdemo.reporting.getprojectbudgetreport;

import com.example.archdemo.project.ProjectModule;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
class GetProjectBudgetReportHandler {

    private final ProjectModule projectModule;

    GetProjectBudgetReportHandler(ProjectModule projectModule) {
        this.projectModule = projectModule;
    }

    ProjectBudgetReportDto handle(GetProjectBudgetReportQuery query) {
        var project = projectModule.getProject(query.projectId());

        var utilization = project.totalBudget().compareTo(BigDecimal.ZERO) > 0
                ? project.consumedBudget()
                .multiply(new BigDecimal("100"))
                .divide(project.totalBudget(), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        return new ProjectBudgetReportDto(
                project.id(),
                project.name(),
                project.client(),
                project.totalBudget(),
                project.consumedBudget(),
                project.remainingBudget(),
                project.currency(),
                project.budgetExceeded(),
                utilization
        );
    }
}
