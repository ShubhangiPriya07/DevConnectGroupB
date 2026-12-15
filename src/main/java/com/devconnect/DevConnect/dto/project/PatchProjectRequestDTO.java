package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

public class PatchProjectRequestDTO {

    @Size(max = 200, message = "Title must not exceed 200 characters")
    @Pattern(regexp = "(?s).*\\S.*", message = "Title must not be blank")
    private String title;

    @Size(max = 4000, message = "Description must not exceed 4000 characters")
    @Pattern(regexp = "(?s).*\\S.*", message = "Description must not be blank")
    private String description;

    @Positive(message = "Owner developer ID must be positive")
    private BigDecimal ownerId;

    @Pattern(
            regexp = "(?i)OPEN|IN_PROGRESS|COMPLETED|CANCELLED",
            message = "Status must be OPEN, IN_PROGRESS, COMPLETED, or CANCELLED"
    )
    private String status;

    private List<@NotBlank(message = "Skill names must not be blank") String> skills;

    public PatchProjectRequestDTO() {}

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(BigDecimal ownerId) {
        this.ownerId = ownerId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<@NotBlank(message = "Skill names must not be blank") String> skills) {
        this.skills = skills;
    }
}
