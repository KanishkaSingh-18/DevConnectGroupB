package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectStatus;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@Transactional
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository,
            DeveloperRepository developerRepository) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
    }

    private ProjectResponseDTO convertToDTO(Project project) {
        ProjectResponseDTO dto = new ProjectResponseDTO();

        dto.setProjectId(project.getProjectId());
        dto.setTitle(project.getTitle());
        dto.setDescription(project.getDescription());
        dto.setStatus(project.getStatus().name());
        dto.setOwnerId(project.getOwner().getDeveloperId());
        dto.setCreatedAt(project.getCreatedAt());
        dto.setUpdatedAt(project.getUpdatedAt());

        return dto;
    }

    private void updateEntity(Project project, CreateProjectRequestDTO requestDTO) {
        project.setTitle(requestDTO.getTitle());
        project.setDescription(requestDTO.getDescription());

        try {
            project.setStatus(ProjectStatus.valueOf(
                    requestDTO.getStatus().toUpperCase()));
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new IllegalArgumentException("Invalid project status");
        }

        Developer owner = developerRepository.findById(requestDTO.getOwnerId())
                .orElseThrow(() -> new IllegalArgumentException("Developer not found"));

        project.setOwner(owner);
    }

    @Override
    public List<ProjectResponseDTO> getAllProjects() {
        return projectRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    @Override
    public ProjectResponseDTO getProjectById(Long projectId) {
        return projectRepository.findById(projectId)
                .map(this::convertToDTO)
                .orElse(null);
    }

    @Override
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId) {
        return projectRepository.findByOwner_DeveloperId(developerId)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    @Override
    public ProjectResponseDTO addProject(CreateProjectRequestDTO requestDTO) {
        Project project = new Project();
        updateEntity(project, requestDTO);

        return convertToDTO(projectRepository.save(project));
    }

    @Override
    public ProjectResponseDTO replaceProject(Long projectId,
            CreateProjectRequestDTO requestDTO) {
        Project project = projectRepository.findById(projectId).orElse(null);

        if (project == null) {
            return null;
        }

        updateEntity(project, requestDTO);

        return convertToDTO(projectRepository.save(project));
    }

    @Override
    public ProjectResponseDTO updateProject(
            Long projectId,
            Map<String, Object> updatedValues) {

        Project project = projectRepository.findById(projectId)
                .orElse(null);

        if (project == null) {
            return null;
        }

        for (Map.Entry<String, Object> entry : updatedValues.entrySet()) {

            String key = entry.getKey();
            Object value = entry.getValue();

            switch (key) {

                case "title" ->
                    project.setTitle((String) value);

                case "description" ->
                    project.setDescription((String) value);

                case "status" -> {
                    try {
                        project.setStatus(
                                ProjectStatus.valueOf(((String) value).toUpperCase()));
                    } catch (Exception e) {
                        throw new IllegalArgumentException("Invalid project status");
                    }
                }

                case "ownerId" -> {
                    Developer owner = developerRepository.findById(
                            ((Number) value).longValue())
                            .orElseThrow(() -> new IllegalArgumentException("Developer not found"));

                    project.setOwner(owner);
                }

                default -> throw new IllegalArgumentException(
                        "Invalid field: " + key);
            }
        }

        return convertToDTO(projectRepository.save(project));
    }
}