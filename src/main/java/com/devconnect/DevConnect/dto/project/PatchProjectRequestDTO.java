package com.devconnect.DevConnect.dto.project;

import java.util.List;

import com.devconnect.DevConnect.dto.skill.SkillDTO;
import com.devconnect.DevConnect.model.ProjectStatus;
import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.validation.constraints.Size;

/**
 * Request DTO for partial project updates (PATCH).
 * Omitted JSON fields leave existing entity values unchanged.
 * Explicit null values clear nullable fields (githubUrl, deployedUrl, techStack)
 * and are rejected for required fields (developerId, title, description, status).
 */
public class PatchProjectRequestDTO {

    private Long developerId;

    @Size(min = 2, max = 200, message = "Title must be between 2 and 200 characters")
    private String title;

    @Size(max = 5000, message = "Description must not exceed 5000 characters")
    private String description;

    private ProjectStatus status;

    private List<SkillDTO> techStack;

    @Size(max = 500, message = "GitHub URL must not exceed 500 characters")
    private String githubUrl;

    @Size(max = 500, message = "Deployed URL must not exceed 500 characters")
    private String deployedUrl;

    @JsonIgnore
    private boolean developerIdProvided;
    @JsonIgnore
    private boolean titleProvided;
    @JsonIgnore
    private boolean descriptionProvided;
    @JsonIgnore
    private boolean statusProvided;
    @JsonIgnore
    private boolean techStackProvided;
    @JsonIgnore
    private boolean githubUrlProvided;
    @JsonIgnore
    private boolean deployedUrlProvided;

    public PatchProjectRequestDTO() {
    }

    public Long getDeveloperId() {
        return developerId;
    }

    public void setDeveloperId(Long developerId) {
        this.developerId = developerId;
        this.developerIdProvided = true;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
        this.titleProvided = true;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
        this.descriptionProvided = true;
    }

    public ProjectStatus getStatus() {
        return status;
    }

    public void setStatus(ProjectStatus status) {
        this.status = status;
        this.statusProvided = true;
    }

    public List<SkillDTO> getTechStack() {
        return techStack;
    }

    public void setTechStack(List<SkillDTO> techStack) {
        this.techStack = techStack;
        this.techStackProvided = true;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
        this.githubUrlProvided = true;
    }

    public String getDeployedUrl() {
        return deployedUrl;
    }

    public void setDeployedUrl(String deployedUrl) {
        this.deployedUrl = deployedUrl;
        this.deployedUrlProvided = true;
    }

    public boolean isDeveloperIdProvided() {
        return developerIdProvided;
    }

    public boolean isTitleProvided() {
        return titleProvided;
    }

    public boolean isDescriptionProvided() {
        return descriptionProvided;
    }

    public boolean isStatusProvided() {
        return statusProvided;
    }

    public boolean isTechStackProvided() {
        return techStackProvided;
    }

    public boolean isGithubUrlProvided() {
        return githubUrlProvided;
    }

    public boolean isDeployedUrlProvided() {
        return deployedUrlProvided;
    }
}
