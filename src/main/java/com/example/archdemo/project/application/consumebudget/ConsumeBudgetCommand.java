package com.example.archdemo.project.application.consumebudget;

import com.example.archdemo.shared.Command;
import com.example.archdemo.shared.Nothing;

import java.math.BigDecimal;
import java.util.UUID;

public record ConsumeBudgetCommand(UUID projectId, BigDecimal amount, String currency) implements Command<Nothing> {
}
