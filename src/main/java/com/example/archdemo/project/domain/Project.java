package com.example.archdemo.project.domain;

import com.example.archdemo.project.domain.events.BudgetExceeded;
import com.example.archdemo.project.domain.events.ProjectCreated;
import com.example.archdemo.project.domain.rules.BudgetMustNotBeNegativeRule;
import com.example.archdemo.shared.BaseEntity;
import com.example.archdemo.shared.Money;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import org.jmolecules.ddd.annotation.AggregateRoot;

@AggregateRoot
@Entity
@Table(name = "projects")
public class Project extends BaseEntity {

    private String name;

    private String client;

    @Embedded
    private Budget budget;

    protected Project() {
        // JPA
    }

    private Project(String name, String client, Budget budget) {
        this.name = name;
        this.client = client;
        this.budget = budget;
    }

    public static Project create(String name, String client, Budget budget) {
        new BudgetMustNotBeNegativeRule(budget.totalBudget()).check();
        var project = new Project(name, client, budget);
        project.registerEvent(new ProjectCreated(project.getId(), name));
        return project;
    }

    public void consumeBudget(Money amount) {
        this.budget.consume(amount);
        if (this.budget.isExceeded()) {
            registerEvent(new BudgetExceeded(getId(), name, budget.totalBudget(), budget.consumed()));
        }
    }

    public String getName() {
        return name;
    }

    public String getClient() {
        return client;
    }

    public Budget getBudget() {
        return budget;
    }
}
