package com.example.archdemo.project.application.createproject;

import com.example.archdemo.project.application.port.ProjectRepository;
import com.example.archdemo.project.domain.Budget;
import com.example.archdemo.project.domain.Project;
import com.example.archdemo.shared.BusinessRuleViolationException;
import com.example.archdemo.shared.Money;
import com.example.archdemo.shared.UseCase;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
public class CreateProjectUseCase implements UseCase<CreateProjectCommand, UUID> {

    private final ProjectRepository projectRepository;

    CreateProjectUseCase(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    @Transactional
    @Override
    public UUID execute(CreateProjectCommand command) {
        if (projectRepository.existsByName(command.name())) {
            throw new BusinessRuleViolationException("A project with this name already exists");
        }

        var budget = new Budget(Money.of(command.budgetAmount(), command.budgetCurrency()));
        var project = Project.create(command.name(), command.client(), budget);

        projectRepository.save(project);
        return project.getId();
    }
}
