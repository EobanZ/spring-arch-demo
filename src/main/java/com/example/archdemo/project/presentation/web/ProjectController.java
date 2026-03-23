package com.example.archdemo.project.presentation.web;

import com.example.archdemo.project.application.createproject.CreateProjectCommand;
import com.example.archdemo.project.application.createproject.CreateProjectUseCase;
import com.example.archdemo.project.application.getproject.GetProjectQuery;
import com.example.archdemo.project.application.getproject.GetProjectUseCase;
import com.example.archdemo.project.presentation.web.createproject.CreateProjectRequest;
import com.example.archdemo.project.presentation.web.createproject.CreateProjectResponse;
import com.example.archdemo.project.presentation.web.getproject.GetProjectResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/projects")
class ProjectController {

    private final CreateProjectUseCase createProjectUseCase;
    private final GetProjectUseCase getProjectUseCase;

    ProjectController(CreateProjectUseCase createProjectUseCase, GetProjectUseCase getProjectUseCase) {
        this.createProjectUseCase = createProjectUseCase;
        this.getProjectUseCase = getProjectUseCase;
    }

    @PostMapping
    ResponseEntity<CreateProjectResponse> createProject(@RequestBody CreateProjectRequest request) {
        var command = new CreateProjectCommand(
                request.name(),
                request.client(),
                request.budgetAmount(),
                request.budgetCurrency()
        );
        var projectId = createProjectUseCase.execute(command);
        return ResponseEntity
                .created(URI.create("/api/projects/" + projectId))
                .body(new CreateProjectResponse(projectId));
    }

    @GetMapping("/{projectId}")
    ResponseEntity<GetProjectResponse> getProject(@PathVariable UUID projectId) {
        var summary = getProjectUseCase.execute(new GetProjectQuery(projectId));
        return ResponseEntity.ok(GetProjectResponse.from(summary));
    }
}
