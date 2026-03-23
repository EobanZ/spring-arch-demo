package com.example.archdemo.reporting.getprojectbudgetreport;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/reports")
class GetProjectBudgetReportController {

    private final GetProjectBudgetReportHandler handler;

    GetProjectBudgetReportController(GetProjectBudgetReportHandler handler) {
        this.handler = handler;
    }

    @GetMapping("/project-budget/{projectId}")
    ResponseEntity<ProjectBudgetReportDto> getProjectBudgetReport(@PathVariable UUID projectId) {
        var report = handler.handle(new GetProjectBudgetReportQuery(projectId));
        return ResponseEntity.ok(report);
    }
}
