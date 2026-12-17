package com.devconnect.DevConnect.dto.developer;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import com.devconnect.DevConnect.dto.skill.SkillDTO;
import com.devconnect.DevConnect.model.Developer;

public class DeveloperResponseDTO {

    private Long id;
    private String name;
    private String email;
    private String phoneNumber;
    private String bio;
    private String city;
    private List<SkillDTO> skills;
    private int activeProjectCount;
    private String linkedInUrl;
    private String gitHubUrl;
    private Double yearsOfExperience;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public DeveloperResponseDTO() {
    }

    public static DeveloperResponseDTO fromEntity(Developer developer) {
        if (developer == null) {
            return null;
        }
        DeveloperResponseDTO dto = new DeveloperResponseDTO();
        dto.setId(developer.getId());
        dto.setName(developer.getName());
        dto.setEmail(developer.getEmail());
        dto.setPhoneNumber(developer.getPhoneNumber());
        dto.setBio(developer.getBio());
        dto.setCity(developer.getCity());
        dto.setSkills(developer.getSkills() == null
                ? Collections.emptyList()
                : developer.getSkills().stream().map(SkillDTO::fromEntity).toList());
        dto.setActiveProjectCount(developer.getActiveProjectCount());
        dto.setLinkedInUrl(developer.getLinkedInURL());
        dto.setGitHubUrl(developer.getGithubInURL());
        dto.setYearsOfExperience(developer.getYearsOfExperience());
        dto.setCreatedAt(developer.getCreatedAt());
        dto.setUpdatedAt(developer.getUpdatedAt());
        return dto;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public List<SkillDTO> getSkills() {
        return skills;
    }

    public void setSkills(List<SkillDTO> skills) {
        this.skills = skills;
    }

    public int getActiveProjectCount() {
        return activeProjectCount;
    }

    public void setActiveProjectCount(int activeProjectCount) {
        this.activeProjectCount = activeProjectCount;
    }

    public String getLinkedInUrl() {
        return linkedInUrl;
    }

    public void setLinkedInUrl(String linkedInUrl) {
        this.linkedInUrl = linkedInUrl;
    }

    public String getGitHubUrl() {
        return gitHubUrl;
    }

    public void setGitHubUrl(String gitHubUrl) {
        this.gitHubUrl = gitHubUrl;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Double yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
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
