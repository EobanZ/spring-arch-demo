package com.example.archdemo.timetracking.domain;

import com.example.archdemo.shared.BaseEntity;
import com.example.archdemo.shared.Money;
import com.example.archdemo.timetracking.domain.events.TimeEntryLogged;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import org.jmolecules.ddd.annotation.AggregateRoot;

import java.time.LocalDate;
import java.util.UUID;

@AggregateRoot
@Entity
@Table(name = "time_entries")
public class TimeEntry extends BaseEntity {

    private UUID projectId;

    private String employeeName;

    private LocalDate date;

    @Embedded
    @AttributeOverride(name = "hours", column = @Column(name = "duration_hours"))
    private Duration duration;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "rate.amount", column = @Column(name = "hourly_rate_amount")),
            @AttributeOverride(name = "rate.currency", column = @Column(name = "hourly_rate_currency"))
    })
    private HourlyRate hourlyRate;

    private String description;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "amount", column = @Column(name = "cost_amount")),
            @AttributeOverride(name = "currency", column = @Column(name = "cost_currency"))
    })
    private Money cost;

    protected TimeEntry() {
        // JPA
    }

    private TimeEntry(UUID projectId, String employeeName, LocalDate date,
                      Duration duration, HourlyRate hourlyRate, String description) {
        this.projectId = projectId;
        this.employeeName = employeeName;
        this.date = date;
        this.duration = duration;
        this.hourlyRate = hourlyRate;
        this.description = description;
        this.cost = hourlyRate.calculateCost(duration);
    }

    public static TimeEntry log(UUID projectId, String employeeName, LocalDate date,
                                Duration duration, HourlyRate hourlyRate, String description) {
        var entry = new TimeEntry(projectId, employeeName, date, duration, hourlyRate, description);
        entry.registerEvent(new TimeEntryLogged(
                entry.getId(),
                projectId,
                employeeName,
                entry.cost.getAmount(),
                entry.cost.getCurrency()
        ));
        return entry;
    }

    public Money calculateCost() {
        return hourlyRate.calculateCost(duration);
    }

    public UUID getProjectId() {
        return projectId;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public LocalDate getDate() {
        return date;
    }

    public Duration getDuration() {
        return duration;
    }

    public HourlyRate getHourlyRate() {
        return hourlyRate;
    }

    public String getDescription() {
        return description;
    }

    public Money getCost() {
        return cost;
    }
}
