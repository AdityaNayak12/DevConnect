package com.devconnect.DevConnect.dto.project;

import java.util.List;

import com.devconnect.DevConnect.dto.skill.SkillDTO;
import com.devconnect.DevConnect.model.ProjectStatus;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for full project replacement (PUT).
 * Replaces title, description, status, githubUrl, deployedUrl, and techStack.
 * If developerId is provided, reassigns ownership to that developer; otherwise retains the existing owner.
 */
public class UpdateProjectRequestDTO {

    private Long developerId;

    @NotBlank(message = "Title is required and must not be blank")
    @Size(min = 2, max = 200, message = "Title must be between 2 and 200 characters")
    private String title;

    @NotBlank(message = "Description is required and must not be blank")
    @Size(max = 5000, message = "Description must not exceed 5000 characters")
    private String description;

    @NotNull(message = "Status is required")
    private ProjectStatus status;

    private List<SkillDTO> techStack;

    @Size(max = 500, message = "GitHub URL must not exceed 500 characters")
    private String githubUrl;

    @Size(max = 500, message = "Deployed URL must not exceed 500 characters")
    private String deployedUrl;

    public UpdateProjectRequestDTO() {
    }

    public Long getDeveloperId() {
        return developerId;
    }

    public void setDeveloperId(Long developerId) {
        this.developerId = developerId;
    }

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

    public ProjectStatus getStatus() {
        return status;
    }

    public void setStatus(ProjectStatus status) {
        this.status = status;
    }

    public List<SkillDTO> getTechStack() {
        return techStack;
    }

    public void setTechStack(List<SkillDTO> techStack) {
        this.techStack = techStack;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }

    public String getDeployedUrl() {
        return deployedUrl;
    }

    public void setDeployedUrl(String deployedUrl) {
        this.deployedUrl = deployedUrl;
    }
}
