package com.example.archdemo.timetracking.application.gettimeentries;

import com.example.archdemo.shared.Query;

import java.util.List;
import java.util.UUID;

public record GetTimeEntriesQuery(UUID projectId) implements Query<List<TimeEntrySummary>> {
}
