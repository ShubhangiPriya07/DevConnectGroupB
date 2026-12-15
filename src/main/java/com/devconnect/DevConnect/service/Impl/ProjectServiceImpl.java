package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.exception.DeveloperNotFoundException;
import com.devconnect.DevConnect.exception.DuplicateProjectException;
import com.devconnect.DevConnect.exception.ProjectNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectStatus;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.ProjectService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    ProjectServiceImpl(ProjectRepository projectRepository,
                       DeveloperRepository developerRepository,
                       SkillRepository skillRepository) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    @Transactional
    public ProjectResponseDTO createProject(CreateProjectRequestDTO requestDTO) {
        Developer owner = findDeveloper(requestDTO.getOwnerId());
        ensureUniqueTitle(owner.getDeveloperId(), requestDTO.getTitle(), null);

        Project project = new Project();
        project.setTitle(requestDTO.getTitle().trim());
        project.setDescription(requestDTO.getDescription().trim());
        project.setOwner(owner);
        project.setStatus(requestDTO.getStatus() == null ? ProjectStatus.OPEN : requestDTO.getStatus());
        project.setSkills(resolveSkills(requestDTO.getSkills()));

        return ProjectResponseDTO.from(projectRepository.save(project));
    }

    @Override
    @Transactional
    public List<ProjectResponseDTO> getAllProjects() {
        return projectRepository.findAll().stream()
                .map(ProjectResponseDTO::from)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ProjectResponseDTO getProjectById(Long projectId) {
        return ProjectResponseDTO.from(findProject(projectId));
    }

    @Override
    @Transactional
    public ProjectResponseDTO replaceProject(Long projectId, UpdateProjectRequestDTO requestDTO) {
        Project project = findProject(projectId);
        Developer owner = findDeveloper(requestDTO.getOwnerId());
        ensureUniqueTitle(owner.getDeveloperId(), requestDTO.getTitle(), projectId);

        project.setTitle(requestDTO.getTitle().trim());
        project.setDescription(requestDTO.getDescription().trim());
        project.setOwner(owner);
        project.setStatus(requestDTO.getStatus());
        project.setSkills(resolveSkills(requestDTO.getSkills()));

        return ProjectResponseDTO.from(projectRepository.save(project));
    }

    @Override
    @Transactional
    public ProjectResponseDTO updateProject(Long projectId, Map<String, Object> updatedValues) {
        Project project = findProject(projectId);
        if (updatedValues == null) {
            return ProjectResponseDTO.from(project);
        }

        if (updatedValues.containsKey("title") && updatedValues.get("title") != null) {
            String title = requireString(updatedValues, "title");
            if (title.isBlank()) {
                throw new IllegalArgumentException("title must not be blank");
            }
            if (title.length() > 200) {
                throw new IllegalArgumentException("title must not exceed 200 characters");
            }
            project.setTitle(title.trim());
        }

        if (updatedValues.containsKey("description") && updatedValues.get("description") != null) {
            String description = requireString(updatedValues, "description");
            if (description.isBlank()) {
                throw new IllegalArgumentException("description must not be blank");
            }
            if (description.length() > 4000) {
                throw new IllegalArgumentException("description must not exceed 4000 characters");
            }
            project.setDescription(description.trim());
        }

        if (updatedValues.containsKey("ownerId") && updatedValues.get("ownerId") != null) {
            Long ownerId = requireLong(updatedValues, "ownerId");
            project.setOwner(findDeveloper(ownerId));
        }

        if (updatedValues.containsKey("status") && updatedValues.get("status") != null) {
            Object statusValue = updatedValues.get("status");
            if (!(statusValue instanceof String statusName)) {
                throw new IllegalArgumentException("status must be a string");
            }
            try {
                project.setStatus(ProjectStatus.valueOf(statusName.trim().toUpperCase()));
            } catch (IllegalArgumentException exception) {
                throw new IllegalArgumentException(
                        "status must be one of: OPEN, IN_PROGRESS, COMPLETED, CANCELLED");
            }
        }

        if (updatedValues.containsKey("skills") && updatedValues.get("skills") != null) {
            Object value = updatedValues.get("skills");
            if (!(value instanceof List<?> skillValues)) {
                throw new IllegalArgumentException("skills must be a list of strings");
            }
            List<String> names = new ArrayList<>();
            for (int index = 0; index < skillValues.size(); index++) {
                Object skillValue = skillValues.get(index);
                if (skillValue == null) {
                    throw new IllegalArgumentException("skills[" + index + "] must not be null");
                }
                if (!(skillValue instanceof String skillName)) {
                    throw new IllegalArgumentException("skills[" + index + "] must be a string");
                }
                if (skillName.isBlank()) {
                    throw new IllegalArgumentException("skills[" + index + "] must not be blank");
                }
                names.add(skillName.trim());
            }
            project.setSkills(resolveSkills(names));
        }

        ensureUniqueTitle(project.getOwner().getDeveloperId(), project.getTitle(), projectId);
        return ProjectResponseDTO.from(projectRepository.save(project));
    }

    @Override
    @Transactional
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            return List.of();
        }
        return projectRepository.findProjectsBySkill(skill.trim()).stream()
                .map(ProjectResponseDTO::from)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId) {
        findDeveloper(developerId);
        return projectRepository.findByOwnerDeveloperId(developerId).stream()
                .map(ProjectResponseDTO::from)
                .collect(Collectors.toList());
    }

    private Project findProject(Long projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ProjectNotFoundException(projectId));
    }

    private Developer findDeveloper(Long developerId) {
        if (developerId == null) {
            throw new IllegalArgumentException("ownerId must not be null");
        }
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new DeveloperNotFoundException(developerId));
    }

    private void ensureUniqueTitle(Long ownerId, String title, Long existingProjectId) {
        if (title == null || title.isBlank()) {
            return;
        }
        projectRepository.findByOwnerDeveloperIdAndTitleIgnoreCase(ownerId, title.trim())
                .ifPresent(project -> {
                    if (!project.getProjectId().equals(existingProjectId)) {
                        throw new DuplicateProjectException(
                                "A project with this title already exists for the owner");
                    }
                });
    }

    private List<Skill> resolveSkills(List<String> skillNames) {
        if (skillNames == null || skillNames.isEmpty()) {
            return new ArrayList<>();
        }

        Map<String, String> normalizedNamesByLowerCase = new LinkedHashMap<>();
        for (String skillName : skillNames) {
            if (skillName == null || skillName.isBlank()) {
                throw new IllegalArgumentException("Skill names must not be blank");
            }
            String normalizedName = skillName.trim();
            normalizedNamesByLowerCase.putIfAbsent(
                    normalizedName.toLowerCase(java.util.Locale.ROOT),
                    normalizedName);
        }

        List<Skill> resolved = new ArrayList<>();
        for (String normalizedName : normalizedNamesByLowerCase.values()) {
            Skill skill = skillRepository.findByNameIgnoreCase(normalizedName)
                    .orElseGet(() -> skillRepository.save(new Skill(normalizedName, "General")));
            resolved.add(skill);
        }
        return resolved;
    }

    private String requireString(Map<String, Object> values, String key) {
        Object value = values.get(key);
        if (!(value instanceof String stringValue)) {
            throw new IllegalArgumentException(key + " must be a string");
        }
        return stringValue;
    }

    private Long requireLong(Map<String, Object> values, String key) {
        Object value = values.get(key);
        if (value instanceof Number number) {
            try {
                long id = new java.math.BigDecimal(number.toString()).longValueExact();
                if (id <= 0) {
                    throw new IllegalArgumentException(key + " must be a positive whole-number ID");
                }
                return id;
            } catch (ArithmeticException | NumberFormatException exception) {
                throw new IllegalArgumentException(
                        key + " must be a positive whole-number ID");
            }
        }
        if (value instanceof String stringValue) {
            String trimmed = stringValue.trim();
            if (!trimmed.matches("[0-9]+")) {
                throw new IllegalArgumentException(
                        key + " must be a positive whole-number ID");
            }
            try {
                long id = Long.parseLong(trimmed);
                if (id <= 0) {
                    throw new IllegalArgumentException(
                            key + " must be a positive whole-number ID");
                }
                return id;
            } catch (NumberFormatException exception) {
                throw new IllegalArgumentException(
                        key + " must be a positive whole-number ID");
            }
        }
        throw new IllegalArgumentException(key + " must be a positive whole-number ID");
    }
}
