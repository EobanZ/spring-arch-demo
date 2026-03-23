package com.example.archdemo.timetracking.application.gettimeentries;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record TimeEntrySummary(
        UUID id,
        UUID projectId,
        String employeeName,
        LocalDate date,
        BigDecimal durationHours,
        BigDecimal costAmount,
        String costCurrency,
        String description
) {
}
