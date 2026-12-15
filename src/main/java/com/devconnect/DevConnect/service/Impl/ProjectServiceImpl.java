package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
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
    public ProjectResponseDTO updateProject(Long projectId, PatchProjectRequestDTO requestDTO) {
        Project project = findProject(projectId);
        if (requestDTO == null) {
            return ProjectResponseDTO.from(project);
        }

        if (requestDTO.getTitle() != null) {
            String title = requestDTO.getTitle();
            if (title.isBlank()) {
                throw new IllegalArgumentException("title must not be blank");
            }
            if (title.length() > 200) {
                throw new IllegalArgumentException("title must not exceed 200 characters");
            }
            project.setTitle(title.trim());
        }

        if (requestDTO.getDescription() != null) {
            String description = requestDTO.getDescription();
            if (description.isBlank()) {
                throw new IllegalArgumentException("description must not be blank");
            }
            if (description.length() > 4000) {
                throw new IllegalArgumentException("description must not exceed 4000 characters");
            }
            project.setDescription(description.trim());
        }

        if (requestDTO.getOwnerId() != null) {
            long ownerId;
            try {
                ownerId = requestDTO.getOwnerId().longValueExact();
            } catch (ArithmeticException exception) {
                throw new IllegalArgumentException("ownerId must be a positive whole-number ID");
            }
            if (ownerId <= 0) {
                throw new IllegalArgumentException("ownerId must be a positive whole-number ID");
            }
            project.setOwner(findDeveloper(ownerId));
        }

        if (requestDTO.getStatus() != null) {
            try {
                project.setStatus(ProjectStatus.valueOf(requestDTO.getStatus().trim().toUpperCase()));
            } catch (IllegalArgumentException exception) {
                throw new IllegalArgumentException(
                        "status must be one of: OPEN, IN_PROGRESS, COMPLETED, CANCELLED");
            }
        }

        if (requestDTO.getSkills() != null) {
            List<String> names = new ArrayList<>();
            for (String skillName : requestDTO.getSkills()) {
                if (skillName == null || skillName.isBlank()) {
                    throw new IllegalArgumentException("Skill names must not be blank");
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

}
