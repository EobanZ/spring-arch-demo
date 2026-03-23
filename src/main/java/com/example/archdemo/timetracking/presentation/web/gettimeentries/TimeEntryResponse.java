package com.example.archdemo.timetracking.presentation.web.gettimeentries;

import com.example.archdemo.timetracking.application.gettimeentries.TimeEntrySummary;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record TimeEntryResponse(
        UUID id,
        UUID projectId,
        String employeeName,
        LocalDate date,
        BigDecimal durationHours,
        BigDecimal costAmount,
        String costCurrency,
        String description
) {
    public static TimeEntryResponse from(TimeEntrySummary summary) {
        return new TimeEntryResponse(
                summary.id(),
                summary.projectId(),
                summary.employeeName(),
                summary.date(),
                summary.durationHours(),
                summary.costAmount(),
                summary.costCurrency(),
                summary.description()
        );
    }
}
