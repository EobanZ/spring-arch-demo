package com.example.archdemo.project;

import com.example.archdemo.project.application.getproject.GetProjectQuery;
import com.example.archdemo.project.application.getproject.GetProjectUseCase;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Public API for the project module. Used by other modules (e.g., reporting).
 * Controllers wire directly to use cases — this module class is inter-module only.
 */
@Service
public class ProjectModule {

    private final GetProjectUseCase getProjectUseCase;

    ProjectModule(GetProjectUseCase getProjectUseCase) {
        this.getProjectUseCase = getProjectUseCase;
    }

    public ProjectData getProject(UUID projectId) {
        var summary = getProjectUseCase.execute(new GetProjectQuery(projectId));
        return new ProjectData(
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
