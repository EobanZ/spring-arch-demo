package com.example.archdemo.timetracking.application.logtimeentry;

import com.example.archdemo.shared.Command;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record LogTimeEntryCommand(
        UUID projectId,
        String employeeName,
        LocalDate date,
        BigDecimal durationHours,
        String description
) implements Command<UUID> {
}
