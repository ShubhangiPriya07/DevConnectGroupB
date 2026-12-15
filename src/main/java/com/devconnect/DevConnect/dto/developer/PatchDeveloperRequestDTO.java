package com.devconnect.DevConnect.dto.developer;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.NotBlank;

import java.util.List;

public class PatchDeveloperRequestDTO {

    @Size(max = 100, message = "Name must not exceed 100 characters")
    @Pattern(regexp = "(?s).*\\S.*", message = "Name must not be blank")
    private String name;

    @Pattern(
            regexp = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$",
            message = "Email must be a valid email address"
    )
    private String email;

    @Pattern(
            regexp = "^\\+?[0-9]{10,15}$",
            message = "Phone number must contain 10 to 15 digits and may start with '+'"
    )
    private String phoneNumber;

    @Size(max = 2000, message = "Bio must not exceed 2000 characters")
    @Pattern(regexp = "(?s).*\\S.*", message = "Bio must not be blank")
    private String bio;

    @Size(max = 100, message = "City must not exceed 100 characters")
    private String city;

    @DecimalMin(value = "0.0", message = "Years of experience cannot be negative")
    @DecimalMax(value = "60.0", message = "Years of experience cannot exceed 60")
    private Double yearsOfExperience;

    @Pattern(
            regexp = "^https?://(www\\.)?github\\.com/[A-Za-z0-9](?:[A-Za-z0-9-]{0,37}[A-Za-z0-9])/?$",
            message = "GitHub URL must be a valid profile URL such as https://github.com/username"
    )
    @JsonAlias("githubUrl")
    private String gitHubUrl;

    @JsonAlias("linkedinUrl")
    @Size(max = 255, message = "LinkedIn URL must not exceed 255 characters")
    @Pattern(
            regexp = "^https?://(www\\.)?linkedin\\.com/in/[A-Za-z0-9_-]+/?(?:[?#].*)?$",
            message = "LinkedIn URL must be a valid profile URL such as https://linkedin.com/in/username"
    )
    private String linkedInUrl;

    private List<@NotBlank(message = "Skill names must not be blank") String> skills;

    public PatchDeveloperRequestDTO() {}

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Double yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
    }

    public String getGitHubUrl() {
        return gitHubUrl;
    }

    public void setGitHubUrl(String gitHubUrl) {
        this.gitHubUrl = gitHubUrl;
    }

    public String getLinkedInUrl() {
        return linkedInUrl;
    }

    public void setLinkedInUrl(String linkedInUrl) {
        this.linkedInUrl = linkedInUrl;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<@NotBlank(message = "Skill names must not be blank") String> skills) {
        this.skills = skills;
    }
}
