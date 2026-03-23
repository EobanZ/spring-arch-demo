package com.example.archdemo.timetracking.application.gettimeentries;

import com.example.archdemo.timetracking.application.port.TimeEntryRepository;
import com.example.archdemo.timetracking.domain.TimeEntry;
import com.example.archdemo.shared.UseCase;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
public class GetTimeEntriesUseCase implements UseCase<GetTimeEntriesQuery, List<TimeEntrySummary>> {

    private final TimeEntryRepository timeEntryRepository;

    GetTimeEntriesUseCase(TimeEntryRepository timeEntryRepository) {
        this.timeEntryRepository = timeEntryRepository;
    }

    @Transactional(readOnly = true)
    @Override
    public List<TimeEntrySummary> execute(GetTimeEntriesQuery query) {
        return timeEntryRepository.findByProjectId(query.projectId())
                .stream()
                .map(this::toSummary)
                .toList();
    }

    private TimeEntrySummary toSummary(TimeEntry entry) {
        return new TimeEntrySummary(
                entry.getId(),
                entry.getProjectId(),
                entry.getEmployeeName(),
                entry.getDate(),
                entry.getDuration().getHours(),
                entry.getCost().getAmount(),
                entry.getCost().getCurrency(),
                entry.getDescription()
        );
    }
}
