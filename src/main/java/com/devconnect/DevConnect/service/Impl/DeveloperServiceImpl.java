package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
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
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^\\+?[0-9]{10,15}$");
    private static final Pattern GITHUB_URL_PATTERN =
            Pattern.compile("^https?://(www\\.)?github\\.com/[A-Za-z0-9](?:[A-Za-z0-9-]{0,37}[A-Za-z0-9])/?$", Pattern.CASE_INSENSITIVE);
    private static final Pattern LINKEDIN_URL_PATTERN =
            Pattern.compile("^https?://(www\\.)?linkedin\\.com/in/[A-Za-z0-9_-]+/?(?:[?#].*)?$", Pattern.CASE_INSENSITIVE);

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
    public DeveloperResponseDTO updateDeveloper(Long developerId, Map<String, Object> updatedValues) {
        Developer developer = findDeveloper(developerId);

        if (updatedValues == null) {
            return DeveloperResponseDTO.from(developer);
        }

        applyOptionalString(updatedValues, "name", developer::setName);
        applyOptionalString(updatedValues, "email", developer::setEmail);
        applyOptionalString(updatedValues, "phoneNumber", developer::setPhoneNumber);
        applyOptionalString(updatedValues, "bio", developer::setBio);
        applyOptionalString(updatedValues, "city", developer::setCity);
        applyOptionalString(updatedValues, "linkedInUrl", developer::setLinkedInURL);
        applyOptionalString(updatedValues, "linkedinUrl", developer::setLinkedInURL);
        applyOptionalString(updatedValues, "gitHubUrl", developer::setGithubInURL);
        applyOptionalString(updatedValues, "githubUrl", developer::setGithubInURL);

        if (updatedValues.containsKey("email") && updatedValues.get("email") != null) {
            validateStringField(updatedValues, "email", EMAIL_PATTERN,
                    "email must be a valid email address");
        }
        if (updatedValues.containsKey("phoneNumber") && updatedValues.get("phoneNumber") != null) {
            validateStringField(updatedValues, "phoneNumber", PHONE_PATTERN,
                    "phoneNumber must contain 10 to 15 digits and may start with '+'");
        }
        if (updatedValues.containsKey("gitHubUrl") && updatedValues.get("gitHubUrl") != null) {
            validateStringField(updatedValues, "gitHubUrl", GITHUB_URL_PATTERN,
                    "gitHubUrl must be a valid GitHub profile URL");
        }
        if (updatedValues.containsKey("githubUrl") && updatedValues.get("githubUrl") != null) {
            validateStringField(updatedValues, "githubUrl", GITHUB_URL_PATTERN,
                    "githubUrl must be a valid GitHub profile URL");
        }
        if (updatedValues.containsKey("linkedInUrl") && updatedValues.get("linkedInUrl") != null) {
            validateStringField(updatedValues, "linkedInUrl", LINKEDIN_URL_PATTERN,
                    "linkedInUrl must be a valid LinkedIn profile URL");
        }
        if (updatedValues.containsKey("linkedinUrl") && updatedValues.get("linkedinUrl") != null) {
            validateStringField(updatedValues, "linkedinUrl", LINKEDIN_URL_PATTERN,
                    "linkedinUrl must be a valid LinkedIn profile URL");
        }
        if (updatedValues.containsKey("city") && updatedValues.get("city") != null) {
            validateOptionalMaxLength(updatedValues, "city", 100,
                    "city must not exceed 100 characters");
        }
        if (updatedValues.containsKey("bio") && updatedValues.get("bio") != null) {
            validateOptionalMaxLength(updatedValues, "bio", 2000,
                    "bio must not exceed 2000 characters");
        }
        if (updatedValues.containsKey("name") && updatedValues.get("name") != null) {
            validateOptionalMaxLength(updatedValues, "name", 100,
                    "name must not exceed 100 characters");
        }

        if (updatedValues.containsKey("yearsOfExperience") && updatedValues.get("yearsOfExperience") != null) {
            Object value = updatedValues.get("yearsOfExperience");
            double years;
            if (value instanceof Number number) {
                years = number.doubleValue();
            } else {
                try {
                    years = Double.parseDouble(value.toString());
                } catch (NumberFormatException exception) {
                    throw new IllegalArgumentException("yearsOfExperience must be a number");
                }
            }
            if (years < 0 || years > 60) {
                throw new IllegalArgumentException("yearsOfExperience must be between 0 and 60");
            }
            developer.setYearsOfExperience(years);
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
            developer.setSkills(resolveSkills(names));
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

    private void applyOptionalString(Map<String, Object> values, String key,
                                     java.util.function.Consumer<String> setter) {
        if (!values.containsKey(key) || values.get(key) == null) {
            return;
        }
        Object value = values.get(key);
        if (!(value instanceof String stringValue)) {
            throw new IllegalArgumentException(key + " must be a string");
        }
        if (List.of("name", "email", "phoneNumber", "bio").contains(key) && stringValue.isBlank()) {
            throw new IllegalArgumentException(key + " must not be blank");
        }
        setter.accept(stringValue);
    }

    private void validateStringField(Map<String, Object> values, String key,
                                     Pattern pattern, String message) {
        Object value = values.get(key);
        if (!(value instanceof String stringValue) || !pattern.matcher(stringValue).matches()) {
            throw new IllegalArgumentException(message);
        }
    }

    private void validateOptionalMaxLength(Map<String, Object> values, String key,
                                           int maxLength, String message) {
        Object value = values.get(key);
        if (value instanceof String stringValue && stringValue.length() > maxLength) {
            throw new IllegalArgumentException(message);
        }
        if (!(value instanceof String)) {
            throw new IllegalArgumentException(key + " must be a string");
        }
    }
}
