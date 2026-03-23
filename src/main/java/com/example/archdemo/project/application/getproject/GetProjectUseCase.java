package com.example.archdemo.project.application.getproject;

import com.example.archdemo.project.application.port.ProjectRepository;
import com.example.archdemo.project.domain.Project;
import com.example.archdemo.shared.UseCase;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class GetProjectUseCase implements UseCase<GetProjectQuery, ProjectSummary> {

    private final ProjectRepository projectRepository;

    GetProjectUseCase(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    @Transactional(readOnly = true)
    @Override
    public ProjectSummary execute(GetProjectQuery query) {
        var project = projectRepository.findById(query.projectId())
                .orElseThrow(() -> new IllegalArgumentException("Project not found: " + query.projectId()));

        return toSummary(project);
    }

    private ProjectSummary toSummary(Project project) {
        var budget = project.getBudget();
        return new ProjectSummary(
                project.getId(),
                project.getName(),
                project.getClient(),
                budget.totalBudget().getAmount(),
                budget.consumed().getAmount(),
                budget.remaining().getAmount(),
                budget.totalBudget().getCurrency(),
                budget.isExceeded()
        );
    }
}
