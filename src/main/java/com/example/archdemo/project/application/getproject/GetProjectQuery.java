package com.example.archdemo.project.application.getproject;

import com.example.archdemo.shared.Query;

import java.util.UUID;

public record GetProjectQuery(UUID projectId) implements Query<ProjectSummary> {
}
