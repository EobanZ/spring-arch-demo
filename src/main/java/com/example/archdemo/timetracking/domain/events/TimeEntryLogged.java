package com.example.archdemo.timetracking.domain.events;

import java.math.BigDecimal;
import java.util.UUID;

public record TimeEntryLogged(
        UUID timeEntryId,
        UUID projectId,
        String employeeName,
        BigDecimal costAmount,
        String costCurrency
) {
}
