package com.example.archdemo.timetracking.presentation.web;

import com.example.archdemo.timetracking.application.gettimeentries.GetTimeEntriesQuery;
import com.example.archdemo.timetracking.application.gettimeentries.GetTimeEntriesUseCase;
import com.example.archdemo.timetracking.application.logtimeentry.LogTimeEntryCommand;
import com.example.archdemo.timetracking.application.logtimeentry.LogTimeEntryUseCase;
import com.example.archdemo.timetracking.presentation.web.gettimeentries.TimeEntryResponse;
import com.example.archdemo.timetracking.presentation.web.logtimeentry.LogTimeEntryRequest;
import com.example.archdemo.timetracking.presentation.web.logtimeentry.LogTimeEntryResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/time-entries")
class TimeTrackingController {

    private final LogTimeEntryUseCase logTimeEntryUseCase;
    private final GetTimeEntriesUseCase getTimeEntriesUseCase;

    TimeTrackingController(LogTimeEntryUseCase logTimeEntryUseCase, GetTimeEntriesUseCase getTimeEntriesUseCase) {
        this.logTimeEntryUseCase = logTimeEntryUseCase;
        this.getTimeEntriesUseCase = getTimeEntriesUseCase;
    }

    @PostMapping
    ResponseEntity<LogTimeEntryResponse> logTimeEntry(@RequestBody LogTimeEntryRequest request) {
        var command = new LogTimeEntryCommand(
                request.projectId(),
                request.employeeName(),
                request.date(),
                request.durationHours(),
                request.description()
        );
        var entryId = logTimeEntryUseCase.execute(command);
        return ResponseEntity
                .created(URI.create("/api/time-entries/" + entryId))
                .body(new LogTimeEntryResponse(entryId));
    }

    @GetMapping("/project/{projectId}")
    ResponseEntity<List<TimeEntryResponse>> getTimeEntries(@PathVariable UUID projectId) {
        var entries = getTimeEntriesUseCase.execute(new GetTimeEntriesQuery(projectId));
        var response = entries.stream().map(TimeEntryResponse::from).toList();
        return ResponseEntity.ok(response);
    }
}
