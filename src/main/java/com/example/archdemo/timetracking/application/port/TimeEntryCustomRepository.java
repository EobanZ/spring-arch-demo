package com.example.archdemo.timetracking.application.port;

import com.example.archdemo.shared.Money;

import java.util.UUID;

public interface TimeEntryCustomRepository {

    Money calculateTotalCostForProject(UUID projectId);
}
