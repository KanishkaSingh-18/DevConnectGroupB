package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.service.ProjectService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping
    public ResponseEntity<List<ProjectResponseDTO>> getAllProjects() {
        List<ProjectResponseDTO> projects = projectService.getAllProjects();
        return ResponseEntity.ok(projects);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProjectResponseDTO> getProjectById(@PathVariable Long id) {
        ProjectResponseDTO project = projectService.getProjectById(id);

        if (project == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(project);
    }

    @GetMapping("/developer/{developerId}")
    public ResponseEntity<List<ProjectResponseDTO>> getProjectsByDeveloperId(
            @PathVariable Long developerId) {

        return ResponseEntity.ok(
                projectService.getProjectsByDeveloperId(developerId));
    }

    @PostMapping
    public ResponseEntity<ProjectResponseDTO> addProject(
            @Valid @RequestBody CreateProjectRequestDTO requestDTO) {

        try {
            ProjectResponseDTO project = projectService.addProject(requestDTO);

            return ResponseEntity.status(HttpStatus.CREATED).body(project);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProjectResponseDTO> replaceProject(
            @PathVariable Long id,
            @Valid @RequestBody CreateProjectRequestDTO requestDTO) {

        try {
            ProjectResponseDTO project = projectService.replaceProject(id, requestDTO);

            if (project == null) {
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok(project);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ProjectResponseDTO> updateProject(
            @PathVariable Long id,
            @RequestBody Map<String, Object> updatedValues) {

        try {
            ProjectResponseDTO project = projectService.updateProject(id, updatedValues);

            if (project == null) {
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok(project);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
}