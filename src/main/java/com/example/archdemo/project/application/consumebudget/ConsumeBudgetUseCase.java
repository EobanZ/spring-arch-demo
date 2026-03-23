package com.example.archdemo.project.application.consumebudget;

import com.example.archdemo.project.application.port.ProjectRepository;
import com.example.archdemo.project.domain.service.BudgetHealthEvaluator;
import com.example.archdemo.shared.Money;
import com.example.archdemo.shared.Nothing;
import com.example.archdemo.shared.UseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class ConsumeBudgetUseCase implements UseCase<ConsumeBudgetCommand, Nothing> {

    private static final Logger log = LoggerFactory.getLogger(ConsumeBudgetUseCase.class);

    private final ProjectRepository projectRepository;
    private final BudgetHealthEvaluator budgetHealthEvaluator;

    ConsumeBudgetUseCase(ProjectRepository projectRepository, BudgetHealthEvaluator budgetHealthEvaluator) {
        this.projectRepository = projectRepository;
        this.budgetHealthEvaluator = budgetHealthEvaluator;
    }

    @Transactional
    @Override
    public Nothing execute(ConsumeBudgetCommand command) {
        var project = projectRepository.findById(command.projectId())
                .orElseThrow(() -> new IllegalArgumentException("Project not found: " + command.projectId()));

        var amount = Money.of(command.amount(), command.currency());
        project.consumeBudget(amount);

        var alertLevel = budgetHealthEvaluator.evaluate(project.getBudget());
        log.info("Budget alert for project {}: {}", command.projectId(), alertLevel);

        projectRepository.save(project);
        return Nothing.INSTANCE;
    }
}
