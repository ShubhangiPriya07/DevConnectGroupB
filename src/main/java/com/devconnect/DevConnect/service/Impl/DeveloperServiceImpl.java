package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.exception.DeveloperNotFoundException;
import com.devconnect.DevConnect.exception.DuplicateDeveloperException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    DeveloperServiceImpl(DeveloperRepository developerRepository, SkillRepository skillRepository) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }


    @Override
    @Transactional
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return developerRepository.findAll().stream()
                .map(DeveloperResponseDTO::from)
                .collect(Collectors.toList());

    }

    @Override
    @Transactional
    public DeveloperResponseDTO getDeveloperByID(Long developerId) {
        Developer developer = developerRepository.findById(developerId)
                .orElseThrow(() -> new DeveloperNotFoundException(developerId));
        return DeveloperResponseDTO.from(developer);
    }

    @Override
    @Transactional
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            return List.of();
        }
        return developerRepository.findDevelopersBySkill(skill.trim()).stream()
                .map(DeveloperResponseDTO::from)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public DeveloperResponseDTO addDeveloper(CreateDeveloperRequestDTO requestDTO) {
        ensureUnique(requestDTO.getEmail(), requestDTO.getPhoneNumber(),
                requestDTO.getGitHubUrl(), requestDTO.getLinkedInUrl(), null);

        Developer newDeveloper = new Developer();
        applyValues(newDeveloper, requestDTO);
        newDeveloper.setSkills(resolveSkills(requestDTO.getSkills()));

        Developer savedDeveloper = developerRepository.save(newDeveloper);

        return DeveloperResponseDTO.from(savedDeveloper);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO replaceDeveloper(Long developerId, CreateDeveloperRequestDTO requestDTO) {
        Developer developer = findDeveloper(developerId);
        ensureUnique(requestDTO.getEmail(), requestDTO.getPhoneNumber(),
                requestDTO.getGitHubUrl(), requestDTO.getLinkedInUrl(), developerId);
        applyValues(developer, requestDTO);
        developer.setSkills(resolveSkills(requestDTO.getSkills()));
        return DeveloperResponseDTO.from(developerRepository.save(developer));
    }

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO requestDTO) {
        Developer developer = findDeveloper(developerId);

        if (requestDTO == null) {
            return DeveloperResponseDTO.from(developer);
        }

        if (requestDTO.getName() != null) {
            developer.setName(requestDTO.getName());
        }
        if (requestDTO.getEmail() != null) {
            developer.setEmail(requestDTO.getEmail());
        }
        if (requestDTO.getPhoneNumber() != null) {
            developer.setPhoneNumber(requestDTO.getPhoneNumber());
        }
        if (requestDTO.getBio() != null) {
            developer.setBio(requestDTO.getBio());
        }
        if (requestDTO.getCity() != null) {
            developer.setCity(requestDTO.getCity());
        }
        if (requestDTO.getGitHubUrl() != null) {
            developer.setGithubInURL(requestDTO.getGitHubUrl());
        }
        if (requestDTO.getLinkedInUrl() != null) {
            developer.setLinkedInURL(requestDTO.getLinkedInUrl());
        }
        if (requestDTO.getYearsOfExperience() != null) {
            developer.setYearsOfExperience(requestDTO.getYearsOfExperience());
        }
        if (requestDTO.getSkills() != null) {
            List<String> skillNames = new ArrayList<>();
            for (String skillName : requestDTO.getSkills()) {
                if (skillName == null || skillName.isBlank()) {
                    throw new IllegalArgumentException("Skill names must not be blank");
                }
                skillNames.add(skillName.trim());
            }
            developer.setSkills(resolveSkills(skillNames));
        }

        ensureUnique(developer.getEmail(), developer.getPhoneNumber(),
                developer.getGithubInURL(), developer.getLinkedInURL(), developerId);
        return DeveloperResponseDTO.from(developerRepository.save(developer));
    }

    private Developer findDeveloper(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new DeveloperNotFoundException(developerId));
    }

    private void ensureUnique(String email, String phoneNumber, String githubUrl,
                              String linkedInUrl, Long existingDeveloperId) {
        developerRepository.findByEmailIgnoreCase(email).ifPresent(developer -> {
            if (!developer.getDeveloperId().equals(existingDeveloperId)) {
                throw new DuplicateDeveloperException(
                        "Developer already exists with the same email");
            }
        });
        developerRepository.findByPhoneNumber(phoneNumber).ifPresent(developer -> {
            if (!developer.getDeveloperId().equals(existingDeveloperId)) {
                throw new DuplicateDeveloperException(
                        "Developer already exists with the same phone number");
            }
        });
        if (githubUrl != null && !githubUrl.isBlank()) {
            developerRepository.findByGithubInURLIgnoreCase(githubUrl).ifPresent(developer -> {
                if (!developer.getDeveloperId().equals(existingDeveloperId)) {
                    throw new DuplicateDeveloperException(
                            "Developer already exists with the same GitHub URL");
                }
            });
        }
        if (linkedInUrl != null && !linkedInUrl.isBlank()) {
            developerRepository.findByLinkedInURLIgnoreCase(linkedInUrl).ifPresent(developer -> {
                if (!developer.getDeveloperId().equals(existingDeveloperId)) {
                    throw new DuplicateDeveloperException(
                            "Developer already exists with the same LinkedIn URL");
                }
            });
        }
    }

    private void applyValues(Developer developer, CreateDeveloperRequestDTO requestDTO) {
        developer.setName(requestDTO.getName());
        developer.setEmail(requestDTO.getEmail());
        developer.setPhoneNumber(requestDTO.getPhoneNumber());
        developer.setBio(requestDTO.getBio());
        developer.setCity(requestDTO.getCity());
        developer.setYearsOfExperience(requestDTO.getYearsOfExperience());
        developer.setGithubInURL(requestDTO.getGitHubUrl());
        developer.setLinkedInURL(requestDTO.getLinkedInUrl());
    }

    private List<Skill> resolveSkills(List<String> skillNames) {
        if (skillNames == null || skillNames.isEmpty()) {
            return new ArrayList<>();
        }

        List<Skill> resolved = new ArrayList<>();
        for (String skillName : skillNames) {
            if (skillName == null || skillName.isBlank()) {
                continue;
            }
            String normalizedName = skillName.trim();
            Skill skill = skillRepository.findByNameIgnoreCase(normalizedName)
                    .orElseGet(() -> skillRepository.save(new Skill(normalizedName, "General")));
            resolved.add(skill);
        }
        return resolved;
    }

}
