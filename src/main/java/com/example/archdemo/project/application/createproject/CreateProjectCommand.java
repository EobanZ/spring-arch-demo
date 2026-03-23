package com.example.archdemo.project.application.createproject;

import com.example.archdemo.shared.Command;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateProjectCommand(String name, String client, BigDecimal budgetAmount, String budgetCurrency) implements Command<UUID> {
}
