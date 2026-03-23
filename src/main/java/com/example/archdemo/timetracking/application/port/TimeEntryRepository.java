package com.example.archdemo.timetracking.application.port;

import com.example.archdemo.timetracking.domain.TimeEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

@org.jmolecules.ddd.annotation.Repository
public interface TimeEntryRepository extends JpaRepository<TimeEntry, UUID>, TimeEntryCustomRepository {

    List<TimeEntry> findByProjectId(UUID projectId);
}
