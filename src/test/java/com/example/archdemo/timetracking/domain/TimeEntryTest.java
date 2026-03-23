package com.example.archdemo.timetracking.domain;

import com.example.archdemo.timetracking.domain.events.TimeEntryLogged;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TimeEntryTest {

    @Test
    void shouldLogTimeEntry() {
        var projectId = UUID.randomUUID();
        var duration = new Duration(new BigDecimal("8"));
        var rate = new HourlyRate(new BigDecimal("150"), "CHF");

        var entry = TimeEntry.log(projectId, "John Doe", LocalDate.of(2026, 3, 17),
                duration, rate, "Foundation design");

        assertThat(entry.getProjectId()).isEqualTo(projectId);
        assertThat(entry.getEmployeeName()).isEqualTo("John Doe");
        assertThat(entry.getCost().getAmount()).isEqualByComparingTo("1200.00");
        assertThat(entry.getCost().getCurrency()).isEqualTo("CHF");
    }

    @Test
    void shouldRegisterTimeEntryLoggedEvent() {
        var projectId = UUID.randomUUID();
        var entry = TimeEntry.log(projectId, "Jane Smith", LocalDate.of(2026, 3, 17),
                new Duration(new BigDecimal("4")), new HourlyRate(new BigDecimal("200"), "CHF"), "Review");

        var events = entry.domainEvents();
        assertThat(events).hasSize(1);
        var event = (TimeEntryLogged) events.iterator().next();
        assertThat(event.projectId()).isEqualTo(projectId);
        assertThat(event.costAmount()).isEqualByComparingTo("800.00");
    }

    @Test
    void shouldRejectZeroDuration() {
        assertThatThrownBy(() -> new Duration(BigDecimal.ZERO))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldRejectDurationOver24Hours() {
        assertThatThrownBy(() -> new Duration(new BigDecimal("25")))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldRejectNegativeHourlyRate() {
        assertThatThrownBy(() -> new HourlyRate(new BigDecimal("-10"), "CHF"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
