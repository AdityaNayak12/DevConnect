package com.devconnect.DevConnect.service.impl;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.skill.SkillDTO;
import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skills;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillsRepository;
import com.devconnect.DevConnect.service.DeveloperService;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillsRepository skillsRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository, SkillsRepository skillsRepository) {
        this.developerRepository = developerRepository;
        this.skillsRepository = skillsRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return developerRepository.findAll().stream()
                .map(DeveloperResponseDTO::fromEntity)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponseDTO getDeveloperById(Long developerId) {
        if (developerId == null) {
            throw new BadRequestException("Developer ID is required");
        }
        Developer developer = developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", developerId));
        return DeveloperResponseDTO.fromEntity(developer);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getDevelopersBySkills(String skill) {
        List<Developer> developers = (skill == null || skill.isBlank())
                ? developerRepository.findAll()
                : developerRepository.getDeveloperBySkill(skill.trim());
        return developers.stream()
                .map(DeveloperResponseDTO::fromEntity)
                .toList();
    }

    @Override
    @Transactional
    public DeveloperResponseDTO addDeveloper(CreateDeveloperRequestDTO requestDTO) {
        if (requestDTO == null) {
            throw new BadRequestException("Request body is required");
        }

        String email = trimRequired(requestDTO.getEmail(), "email");
        String phoneNumber = trimRequired(requestDTO.getPhoneNumber(), "phoneNumber");
        String linkedInUrl = normalizeBlankToNull(requestDTO.getLinkedInUrl());
        String gitHubUrl = normalizeBlankToNull(requestDTO.getGitHubUrl());

        validateUniqueness(null, email, phoneNumber, linkedInUrl, gitHubUrl);

        Developer newDeveloper = new Developer();
        newDeveloper.setName(trimRequired(requestDTO.getName(), "name"));
        newDeveloper.setEmail(email);
        newDeveloper.setPhoneNumber(phoneNumber);
        newDeveloper.setBio(normalizeBlankToNull(requestDTO.getBio()));
        newDeveloper.setCity(normalizeBlankToNull(requestDTO.getCity()));
        newDeveloper.setYearsOfExperience(
                requestDTO.getYearsOfExperience() != null ? requestDTO.getYearsOfExperience().doubleValue() : null);
        newDeveloper.setGithubInURL(gitHubUrl);
        newDeveloper.setLinkedInURL(linkedInUrl);
        newDeveloper.setSkills(resolveSkills(requestDTO.getSkills()));

        Developer savedDeveloper = developerRepository.save(newDeveloper);
        return DeveloperResponseDTO.fromEntity(savedDeveloper);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO requestDTO) {
        if (developerId == null) {
            throw new BadRequestException("Developer ID is required");
        }
        if (requestDTO == null) {
            throw new BadRequestException("Request body is required");
        }

        Developer existing = developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", developerId));

        String email = trimRequired(requestDTO.getEmail(), "email");
        String phoneNumber = trimRequired(requestDTO.getPhoneNumber(), "phoneNumber");
        String linkedInUrl = normalizeBlankToNull(requestDTO.getLinkedInUrl());
        String gitHubUrl = normalizeBlankToNull(requestDTO.getGitHubUrl());

        validateUniqueness(developerId, email, phoneNumber, linkedInUrl, gitHubUrl);

        existing.setName(trimRequired(requestDTO.getName(), "name"));
        existing.setEmail(email);
        existing.setPhoneNumber(phoneNumber);
        existing.setBio(normalizeBlankToNull(requestDTO.getBio()));
        existing.setCity(normalizeBlankToNull(requestDTO.getCity()));
        existing.setYearsOfExperience(requestDTO.getYearsOfExperience());
        existing.setLinkedInURL(linkedInUrl);
        existing.setGithubInURL(gitHubUrl);
        existing.setSkills(resolveSkills(requestDTO.getSkills()));

        Developer saved = developerRepository.save(existing);
        return DeveloperResponseDTO.fromEntity(saved);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO requestDTO) {
        if (developerId == null) {
            throw new BadRequestException("Developer ID is required");
        }
        Developer existing = developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", developerId));

        if (requestDTO == null) {
            return DeveloperResponseDTO.fromEntity(existing);
        }

        if (requestDTO.isNameProvided()) {
            existing.setName(trimRequired(requestDTO.getName(), "name"));
        }
        if (requestDTO.isEmailProvided()) {
            String email = trimRequired(requestDTO.getEmail(), "email");
            checkEmailUnique(developerId, email);
            existing.setEmail(email);
        }
        if (requestDTO.isPhoneNumberProvided()) {
            String phoneNumber = trimRequired(requestDTO.getPhoneNumber(), "phoneNumber");
            checkPhoneUnique(developerId, phoneNumber);
            existing.setPhoneNumber(phoneNumber);
        }
        if (requestDTO.isBioProvided()) {
            existing.setBio(normalizeBlankToNull(requestDTO.getBio()));
        }
        if (requestDTO.isCityProvided()) {
            existing.setCity(normalizeBlankToNull(requestDTO.getCity()));
        }
        if (requestDTO.isYearsOfExperienceProvided()) {
            existing.setYearsOfExperience(requestDTO.getYearsOfExperience());
        }
        if (requestDTO.isLinkedInUrlProvided()) {
            String linkedInUrl = normalizeBlankToNull(requestDTO.getLinkedInUrl());
            if (linkedInUrl != null) {
                checkLinkedInUnique(developerId, linkedInUrl);
            }
            existing.setLinkedInURL(linkedInUrl);
        }
        if (requestDTO.isGitHubUrlProvided()) {
            String gitHubUrl = normalizeBlankToNull(requestDTO.getGitHubUrl());
            if (gitHubUrl != null) {
                checkGitHubUnique(developerId, gitHubUrl);
            }
            existing.setGithubInURL(gitHubUrl);
        }
        if (requestDTO.isSkillsProvided()) {
            existing.setSkills(resolveSkills(requestDTO.getSkills()));
        }

        Developer saved = developerRepository.save(existing);
        return DeveloperResponseDTO.fromEntity(saved);
    }

    private void validateUniqueness(
            Long currentDeveloperId,
            String email,
            String phoneNumber,
            String linkedInUrl,
            String gitHubUrl) {
        checkEmailUnique(currentDeveloperId, email);
        checkPhoneUnique(currentDeveloperId, phoneNumber);
        if (linkedInUrl != null) {
            checkLinkedInUnique(currentDeveloperId, linkedInUrl);
        }
        if (gitHubUrl != null) {
            checkGitHubUnique(currentDeveloperId, gitHubUrl);
        }
    }

    private void checkEmailUnique(Long currentDeveloperId, String email) {
        developerRepository.findByEmailIgnoreCase(email).ifPresent(found -> {
            if (!found.getId().equals(currentDeveloperId)) {
                throw new DuplicateResourceException("Developer already exists with email: " + email);
            }
        });
    }

    private void checkPhoneUnique(Long currentDeveloperId, String phoneNumber) {
        developerRepository.findByPhoneNumber(phoneNumber).ifPresent(found -> {
            if (!found.getId().equals(currentDeveloperId)) {
                throw new DuplicateResourceException("Developer already exists with phoneNumber: " + phoneNumber);
            }
        });
    }

    private void checkLinkedInUnique(Long currentDeveloperId, String linkedInUrl) {
        developerRepository.findByLinkedInURL(linkedInUrl).ifPresent(found -> {
            if (!found.getId().equals(currentDeveloperId)) {
                throw new DuplicateResourceException("Developer already exists with linkedInUrl: " + linkedInUrl);
            }
        });
    }

    private void checkGitHubUnique(Long currentDeveloperId, String gitHubUrl) {
        developerRepository.findByGithubInURL(gitHubUrl).ifPresent(found -> {
            if (!found.getId().equals(currentDeveloperId)) {
                throw new DuplicateResourceException("Developer already exists with gitHubUrl: " + gitHubUrl);
            }
        });
    }

    private List<Skills> resolveSkills(List<SkillDTO> skillDTOs) {
        List<Skills> resolved = new ArrayList<>();
        if (skillDTOs == null || skillDTOs.isEmpty()) {
            return resolved;
        }
        Set<Long> seenSkillIds = new LinkedHashSet<>();
        for (SkillDTO dto : skillDTOs) {
            if (dto == null) {
                continue;
            }
            Skills skill;
            if (dto.getSkillId() != null) {
                skill = skillsRepository.findById(dto.getSkillId())
                        .orElseThrow(() -> new ResourceNotFoundException("Skill", "id", dto.getSkillId()));
            } else if (dto.getName() != null && !dto.getName().isBlank()) {
                String trimmedName = dto.getName().trim();
                skill = skillsRepository.findByNameIgnoreCase(trimmedName)
                        .orElseGet(() -> {
                            String category = (dto.getCategory() == null || dto.getCategory().isBlank())
                                    ? "General"
                                    : dto.getCategory().trim();
                            return skillsRepository.save(new Skills(null, trimmedName, category));
                        });
            } else {
                throw new BadRequestException("Each skill must specify either skillId or a non-blank name");
            }
            if (seenSkillIds.add(skill.getSkillId())) {
                resolved.add(skill);
            }
        }
        return resolved;
    }

    private String trimRequired(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new BadRequestException("Field '" + fieldName + "' must not be null or blank");
        }
        return value.trim();
    }

    private String normalizeBlankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
