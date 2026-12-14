package com.devconnect.DevConnect.dto.project;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import com.devconnect.DevConnect.dto.developer.DeveloperSummaryDTO;
import com.devconnect.DevConnect.dto.skill.SkillDTO;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectStatus;

public class ProjectResponseDTO {

    private Long id;
    private Long developerId;
    private DeveloperSummaryDTO owner;
    private String title;
    private String description;
    private ProjectStatus status;
    private List<SkillDTO> techStack;
    private String githubUrl;
    private String deployedUrl;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public ProjectResponseDTO() {
    }

    public static ProjectResponseDTO fromEntity(Project project) {
        if (project == null) {
            return null;
        }
        ProjectResponseDTO dto = new ProjectResponseDTO();
        dto.setId(project.getId());
        dto.setDeveloperId(project.getOwner() != null ? project.getOwner().getId() : project.getDeveloperId());
        dto.setOwner(DeveloperSummaryDTO.fromEntity(project.getOwner()));
        dto.setTitle(project.getTitle());
        dto.setDescription(project.getDescription());
        dto.setStatus(project.getStatus());
        dto.setTechStack(project.getTechStack() == null
                ? Collections.emptyList()
                : project.getTechStack().stream().map(SkillDTO::fromEntity).toList());
        dto.setGithubUrl(project.getGithubUrl());
        dto.setDeployedUrl(project.getDeployedUrl());
        dto.setCreatedAt(project.getCreatedAt());
        dto.setUpdatedAt(project.getUpdatedAt());
        return dto;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getDeveloperId() {
        return developerId;
    }

    public void setDeveloperId(Long developerId) {
        this.developerId = developerId;
    }

    public DeveloperSummaryDTO getOwner() {
        return owner;
    }

    public void setOwner(DeveloperSummaryDTO owner) {
        this.owner = owner;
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
