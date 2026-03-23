package com.example.archdemo.timetracking.infrastructure.persistence;

import com.example.archdemo.shared.Money;
import com.example.archdemo.timetracking.application.port.TimeEntryCustomRepository;
import jakarta.persistence.EntityManager;

import java.math.BigDecimal;
import java.util.UUID;

class TimeEntryCustomRepositoryImpl implements TimeEntryCustomRepository {

    private final EntityManager entityManager;

    TimeEntryCustomRepositoryImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public Money calculateTotalCostForProject(UUID projectId) {
        var result = entityManager.createQuery(
                        "SELECT COALESCE(SUM(t.cost.amount), 0), t.cost.currency " +
                                "FROM TimeEntry t WHERE t.projectId = :projectId GROUP BY t.cost.currency",
                        Object[].class)
                .setParameter("projectId", projectId)
                .getResultList();

        if (result.isEmpty()) {
            return Money.zero("CHF");
        }

        var row = result.getFirst();
        return Money.of((BigDecimal) row[0], (String) row[1]);
    }
}
