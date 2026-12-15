package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public DeveloperServiceImpl(
            DeveloperRepository developerRepository,
            SkillRepository skillRepository) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    // Convert Developer entity into response DTO
    private DeveloperResponseDTO convertToDTO(Developer developer) {

        DeveloperResponseDTO dto = new DeveloperResponseDTO();

        dto.setDeveloperId(developer.getDeveloperId());
        dto.setName(developer.getName());
        dto.setEmail(developer.getEmail());
        dto.setPhoneNumber(developer.getPhoneNumber());
        dto.setBio(developer.getBio());
        dto.setCity(developer.getCity());

        dto.setYearsOfExperience(
                developer.getYearsOfExperience() != null
                        ? developer.getYearsOfExperience().intValue()
                        : null);

        dto.setLinkedInURL(developer.getLinkedInURL());
        dto.setGithubInURL(developer.getGithubInURL());

        dto.setCreatedAt(developer.getCreatedAt());
        dto.setUpdatedAt(developer.getUpdatedAt());

        dto.setSkills(
                developer.getSkills() == null
                        ? List.of()
                        : developer.getSkills().stream()
                                .map(Skill::getName)
                                .toList());

        return dto;
    }

    // Assign existing skills to a developer
    private void updateSkills(Developer developer, List<String> skillNames) {

        if (skillNames == null || skillNames.isEmpty()) {
            developer.getSkills().clear();
            return;
        }

        List<String> uniqueNames = skillNames.stream()
                .distinct()
                .toList();

        List<Skill> skills = skillRepository.findByNameIn(uniqueNames);

        if (skills.size() != uniqueNames.size()) {
            throw new IllegalArgumentException(
                    "One or more skills do not exist");
        }

        developer.getSkills().clear();
        developer.getSkills().addAll(skills);
    }

    // Map request DTO fields into Developer entity
    private void updateEntity(
            Developer developer,
            CreateDeveloperRequestDTO requestDTO) {

        developer.setName(requestDTO.getName());
        developer.setEmail(requestDTO.getEmail());
        developer.setPhoneNumber(requestDTO.getPhoneNumber());
        developer.setBio(requestDTO.getBio());
        developer.setCity(requestDTO.getCity());

        developer.setYearsOfExperience(
                requestDTO.getYearsOfExperience().doubleValue());

        developer.setLinkedInURL(requestDTO.getLinkedInURL());
        developer.setGithubInURL(requestDTO.getGithubInURL());

        updateSkills(developer, requestDTO.getSkills());
    }

    @Override
    @Transactional
    public List<DeveloperResponseDTO> getAllDevelopers() {

        return developerRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    @Override
    @Transactional
    public DeveloperResponseDTO getDeveloperByID(Long developerId) {

        return developerRepository.findById(developerId)
                .map(this::convertToDTO)
                .orElse(null);
    }

    @Override
    @Transactional
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {

        return developerRepository.findDevelopersBySkill(skill)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    @Override
    @Transactional
    public DeveloperResponseDTO addDeveloper(
            CreateDeveloperRequestDTO requestDTO) {

        if (developerRepository.findByEmailOrPhoneNumber(
                requestDTO.getEmail(),
                requestDTO.getPhoneNumber()).isPresent()) {
            return null;
        }

        Developer developer = new Developer();
        updateEntity(developer, requestDTO);

        Developer savedDeveloper = developerRepository.save(developer);

        return convertToDTO(savedDeveloper);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO replaceDeveloper(
            Long developerId,
            CreateDeveloperRequestDTO requestDTO) {

        Developer developer = developerRepository.findById(developerId)
                .orElse(null);

        if (developer == null) {
            return null;
        }

        var existing = developerRepository.findByEmailOrPhoneNumber(
                requestDTO.getEmail(),
                requestDTO.getPhoneNumber());

        if (existing.isPresent()
                && !existing.get().getDeveloperId().equals(developerId)) {
            return null;
        }

        updateEntity(developer, requestDTO);

        return convertToDTO(developerRepository.save(developer));
    }

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(
            Long developerId,
            Map<String, Object> updatedValues) {

        Developer developer = developerRepository.findById(developerId)
                .orElse(null);

        if (developer == null) {
            return null;
        }

        for (Map.Entry<String, Object> entry : updatedValues.entrySet()) {

            String key = entry.getKey();
            Object value = entry.getValue();

            switch (key) {

                case "name" ->
                    developer.setName((String) value);

                case "email" ->
                    developer.setEmail((String) value);

                case "phoneNumber" ->
                    developer.setPhoneNumber((String) value);

                case "bio" ->
                    developer.setBio((String) value);

                case "city" ->
                    developer.setCity((String) value);

                case "yearsOfExperience" ->
                    developer.setYearsOfExperience(
                            ((Number) value).doubleValue());

                case "linkedInURL" ->
                    developer.setLinkedInURL((String) value);

                case "githubInURL" ->
                    developer.setGithubInURL((String) value);

                case "skills" -> {
                    if (value != null && !(value instanceof List<?>)) {
                        throw new IllegalArgumentException(
                                "Skills must be a list");
                    }

                    List<String> skillNames = value == null
                            ? List.of()
                            : ((List<?>) value).stream()
                                    .map(item -> {
                                        if (!(item instanceof String)) {
                                            throw new IllegalArgumentException(
                                                    "Skill names must be strings");
                                        }
                                        return (String) item;
                                    })
                                    .toList();

                    updateSkills(developer, skillNames);
                }

                default ->
                    throw new IllegalArgumentException(
                            "Invalid field: " + key);
            }
        }

        return convertToDTO(developerRepository.save(developer));
    }
}
