package com.devconnect.DevConnect.dto.developer;

import java.util.List;

import com.devconnect.DevConnect.dto.skill.SkillDTO;
import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for partial developer updates (PATCH).
 * Omitted JSON fields leave existing entity values unchanged.
 * Explicit null values clear nullable fields (bio, city, yearsOfExperience, gitHubUrl, linkedInUrl, skills)
 * and are rejected for required fields (name, email, phoneNumber).
 */
public class PatchDeveloperRequestDTO {

    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String name;

    @Email(message = "Email must be a valid email address")
    private String email;

    @Pattern(
            regexp = "^[+]?[0-9\\-\\s]{7,20}$",
            message = "Phone number must be 7-20 characters and contain only digits, spaces, hyphens, or an optional leading +"
    )
    private String phoneNumber;

    @Size(max = 2000, message = "Bio must not exceed 2000 characters")
    private String bio;

    @Size(max = 100, message = "City must not exceed 100 characters")
    private String city;

    @Min(value = 0, message = "Years of experience cannot be negative")
    @Max(value = 60, message = "Years of experience cannot exceed 60")
    private Double yearsOfExperience;

    @Pattern(
            regexp = "^[a-zA-Z0-9]([a-zA-Z0-9-]{0,37}[a-zA-Z0-9])?$",
            message = "GitHub username must be 1-39 characters and may only contain "
                    + "alphanumeric characters or single hyphens, and cannot begin or end with a hyphen"
    )
    private String gitHubUrl;

    @Size(max = 255, message = "LinkedIn URL must not exceed 255 characters")
    private String linkedInUrl;

    private List<SkillDTO> skills;

    @JsonIgnore
    private boolean nameProvided;
    @JsonIgnore
    private boolean emailProvided;
    @JsonIgnore
    private boolean phoneNumberProvided;
    @JsonIgnore
    private boolean bioProvided;
    @JsonIgnore
    private boolean cityProvided;
    @JsonIgnore
    private boolean yearsOfExperienceProvided;
    @JsonIgnore
    private boolean gitHubUrlProvided;
    @JsonIgnore
    private boolean linkedInUrlProvided;
    @JsonIgnore
    private boolean skillsProvided;

    public PatchDeveloperRequestDTO() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
        this.nameProvided = true;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
        this.emailProvided = true;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
        this.phoneNumberProvided = true;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
        this.bioProvided = true;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
        this.cityProvided = true;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Double yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
        this.yearsOfExperienceProvided = true;
    }

    public String getGitHubUrl() {
        return gitHubUrl;
    }

    public void setGitHubUrl(String gitHubUrl) {
        this.gitHubUrl = gitHubUrl;
        this.gitHubUrlProvided = true;
    }

    public String getLinkedInUrl() {
        return linkedInUrl;
    }

    public void setLinkedInUrl(String linkedInUrl) {
        this.linkedInUrl = linkedInUrl;
        this.linkedInUrlProvided = true;
    }

    public List<SkillDTO> getSkills() {
        return skills;
    }

    public void setSkills(List<SkillDTO> skills) {
        this.skills = skills;
        this.skillsProvided = true;
    }

    public boolean isNameProvided() {
        return nameProvided;
    }

    public boolean isEmailProvided() {
        return emailProvided;
    }

    public boolean isPhoneNumberProvided() {
        return phoneNumberProvided;
    }

    public boolean isBioProvided() {
        return bioProvided;
    }

    public boolean isCityProvided() {
        return cityProvided;
    }

    public boolean isYearsOfExperienceProvided() {
        return yearsOfExperienceProvided;
    }

    public boolean isGitHubUrlProvided() {
        return gitHubUrlProvided;
    }

    public boolean isLinkedInUrlProvided() {
        return linkedInUrlProvided;
    }

    public boolean isSkillsProvided() {
        return skillsProvided;
    }
}
