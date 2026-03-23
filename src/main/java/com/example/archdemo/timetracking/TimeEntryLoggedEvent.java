package com.example.archdemo.timetracking;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Integration event published by the timetracking module for external consumers.
 * Other modules listen to this event, not to the internal domain event.
 */
public record TimeEntryLoggedEvent(
        UUID timeEntryId,
        UUID projectId,
        String employeeName,
        BigDecimal costAmount,
        String costCurrency
) {
}
