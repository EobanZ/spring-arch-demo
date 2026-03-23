package com.example.archdemo.project.application.port;

import com.example.archdemo.project.domain.Project;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

@org.jmolecules.ddd.annotation.Repository
public interface ProjectRepository extends JpaRepository<Project, UUID> {

    boolean existsByName(String name);
}
