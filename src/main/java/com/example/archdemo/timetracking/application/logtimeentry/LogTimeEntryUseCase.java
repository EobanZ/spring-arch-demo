package com.example.archdemo.timetracking.application.logtimeentry;

import com.example.archdemo.timetracking.application.port.TimeEntryRepository;
import com.example.archdemo.timetracking.application.services.HourlyRateService;
import com.example.archdemo.timetracking.domain.Duration;
import com.example.archdemo.timetracking.domain.TimeEntry;
import com.example.archdemo.shared.UseCase;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
public class LogTimeEntryUseCase implements UseCase<LogTimeEntryCommand, UUID> {

    private final TimeEntryRepository timeEntryRepository;
    private final HourlyRateService hourlyRateService;

    LogTimeEntryUseCase(TimeEntryRepository timeEntryRepository, HourlyRateService hourlyRateService) {
        this.timeEntryRepository = timeEntryRepository;
        this.hourlyRateService = hourlyRateService;
    }

    @Transactional
    @Override
    public UUID execute(LogTimeEntryCommand command) {
        var rate = hourlyRateService.getRate(command.employeeName());
        var duration = new Duration(command.durationHours());

        var entry = TimeEntry.log(
                command.projectId(),
                command.employeeName(),
                command.date(),
                duration,
                rate,
                command.description()
        );

        timeEntryRepository.save(entry);
        return entry.getId();
    }
}
