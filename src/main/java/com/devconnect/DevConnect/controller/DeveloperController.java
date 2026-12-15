package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.service.DeveloperService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/developers")
public class DeveloperController {

    private final DeveloperService developerService;

    public DeveloperController(DeveloperService developerService) {
        this.developerService = developerService;
    }

    // Get all developers
    @GetMapping
    public ResponseEntity<List<DeveloperResponseDTO>> getAllDevelopers() {

        List<DeveloperResponseDTO> developers = developerService.getAllDevelopers();

        if (developers == null || developers.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(developers);
    }

    // Get developer by ID
    @GetMapping("/{id}")
    public ResponseEntity<DeveloperResponseDTO> getDeveloperByID(
            @PathVariable Long id) {

        DeveloperResponseDTO developer = developerService.getDeveloperByID(id);

        if (developer == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(developer);
    }

    // Search developers by skill
    @GetMapping("/search")
    public ResponseEntity<List<DeveloperResponseDTO>> getDevelopersBySkill(
            @RequestParam String skill) {

        return ResponseEntity.ok(
                developerService.getDevelopersBySkill(skill));
    }

    // Create developer
    @PostMapping
    public ResponseEntity<DeveloperResponseDTO> addDeveloper(
            @Valid @RequestBody CreateDeveloperRequestDTO request) {

        DeveloperResponseDTO response = developerService.addDeveloper(request);

        if (response == null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Full update
    @PutMapping("/{id}")
    public ResponseEntity<DeveloperResponseDTO> replaceDeveloper(
            @PathVariable Long id,
            @Valid @RequestBody CreateDeveloperRequestDTO request) {

        DeveloperResponseDTO updatedDeveloper = developerService.replaceDeveloper(id, request);

        if (updatedDeveloper == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(updatedDeveloper);
    }

    // Partial update
    @PatchMapping("/{id}")
    public ResponseEntity<DeveloperResponseDTO> updateDeveloper(
            @PathVariable Long id,
            @RequestBody Map<String, Object> updatedValues) {

        DeveloperResponseDTO updatedDeveloper = developerService.updateDeveloper(id, updatedValues);

        if (updatedDeveloper == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(updatedDeveloper);
    }
}
