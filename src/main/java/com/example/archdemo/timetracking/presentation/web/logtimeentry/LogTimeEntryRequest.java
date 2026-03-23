package com.example.archdemo.timetracking.presentation.web.logtimeentry;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record LogTimeEntryRequest(
        UUID projectId,
        String employeeName,
        LocalDate date,
        BigDecimal durationHours,
        String description
) {
}
