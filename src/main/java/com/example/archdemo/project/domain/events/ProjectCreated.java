package com.example.archdemo.project.domain.events;

import java.util.UUID;

public record ProjectCreated(UUID projectId, String projectName) {
}
