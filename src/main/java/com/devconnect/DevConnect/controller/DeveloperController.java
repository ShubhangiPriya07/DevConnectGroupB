package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.service.DeveloperService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/developers")
public class DeveloperController {

    /*
    Constructor Injection
     */
    private final DeveloperService developerService;

    public DeveloperController(DeveloperService developerService) {
        this.developerService = developerService;
    }


    @GetMapping
    public ResponseEntity<List<DeveloperResponseDTO>> getAllDevelopers() {
        List<DeveloperResponseDTO> allDevelopers = developerService.getAllDevelopers();

        if(allDevelopers == null || allDevelopers.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(allDevelopers);
    }

    // Path Variable
    @GetMapping("/{id}")
    public ResponseEntity<DeveloperResponseDTO> getDeveloperByID(@PathVariable Long id) {
        DeveloperResponseDTO responseDTO = developerService.getDeveloperByID(id);

        if(responseDTO == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        return ResponseEntity.ok(responseDTO);

    }

    @GetMapping("/search")
    public ResponseEntity<List<DeveloperResponseDTO>> getDevelopersBySkill(
            @RequestParam String skill
    ) {

        List<DeveloperResponseDTO> developerWithSkills = developerService.getDevelopersBySkill(skill);

        if(developerWithSkills == null || developerWithSkills.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(developerWithSkills);
    }

    @PostMapping
    public ResponseEntity<DeveloperResponseDTO> addDeveloper(@Valid @RequestBody CreateDeveloperRequestDTO request) {

        DeveloperResponseDTO responseDTO = developerService.addDeveloper(request);

        if(responseDTO == null)
        {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO);

    }
    @PutMapping("/{id}")
    public ResponseEntity<DeveloperResponseDTO> replaceDeveloper(
            @PathVariable Long id,
            @Valid @RequestBody CreateDeveloperRequestDTO request) {
        return ResponseEntity.ok(developerService.replaceDeveloper(id, request));

    }

    @PatchMapping("/{id}")
    public ResponseEntity<DeveloperResponseDTO> updateDeveloper(
            @PathVariable Long id,
            @Valid @RequestBody PatchDeveloperRequestDTO request) {
        return ResponseEntity.ok(developerService.updateDeveloper(id, request));
    }


}
