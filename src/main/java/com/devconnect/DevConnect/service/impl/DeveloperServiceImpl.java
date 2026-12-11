package com.devconnect.DevConnect.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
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
    public List<Developer> getAllDevelopers() {
        return developerRepository.findAll();
    }

    @Override
    public Developer getDeveloperById(Long developerId) {
        if (developerId == null) {
            return null;
        }
        return developerRepository.findById(developerId).orElse(null);
    }

    @Override
    public List<Developer> getDevelopersBySkills(String skill) {
        if (skill == null || skill.isBlank()) {
            return developerRepository.findAll();
        }
        return developerRepository.getDeveloperBySkill(skill);
    }

    @Override
    public DeveloperResponseDTO addDeveloper(CreateDeveloperRequestDTO requestDTO) {
        if (requestDTO == null) {
            return null;
        }
        if (developerRepository.findByEmailOrPhoneNumber(requestDTO.getEmail(), requestDTO.getPhoneNumber()).isPresent()) {
            return null;
        }

        Developer newDeveloper = new Developer();
        newDeveloper.setName(requestDTO.getName());
        newDeveloper.setEmail(requestDTO.getEmail());
        newDeveloper.setPhoneNumber(requestDTO.getPhoneNumber());
        newDeveloper.setBio(requestDTO.getBio());
        newDeveloper.setCity(requestDTO.getCity());
        newDeveloper.setYearsOfExperience(
                requestDTO.getYearsOfExperience() != null ? requestDTO.getYearsOfExperience().doubleValue() : null);
        newDeveloper.setGithubInURL(requestDTO.getGitHubUrl());
        newDeveloper.setLinkedInURL(requestDTO.getLinkedInUrl());
        newDeveloper.setSkills(resolveSkills(requestDTO.getSkills()));

        Developer savedDeveloper = developerRepository.save(newDeveloper);
        return DeveloperResponseDTO.fromEntity(savedDeveloper);
    }

    @Override
    public Developer replaceDeveloper(Long developerId, Developer newDeveloper) {
        if (developerId == null || newDeveloper == null) {
            return null;
        }
        Developer existing = developerRepository.findById(developerId).orElse(null);
        if (existing == null) {
            return null;
        }

        existing.setName(newDeveloper.getName());
        existing.setEmail(newDeveloper.getEmail());
        existing.setPhoneNumber(newDeveloper.getPhoneNumber());
        existing.setBio(newDeveloper.getBio());
        existing.setCity(newDeveloper.getCity());
        existing.setSkills(resolveSkills(newDeveloper.getSkills()));
        existing.setLinkedInURL(newDeveloper.getLinkedInURL());
        existing.setGithubInURL(newDeveloper.getGithubInURL());
        existing.setYearsOfExperience(newDeveloper.getYearsOfExperience());

        return developerRepository.save(existing);
    }

    @Override
    public Developer updateDeveloper(Long developerId, Map<String, Object> updatedValues) {
        if (developerId == null) {
            return null;
        }
        Developer existing = developerRepository.findById(developerId).orElse(null);
        if (existing == null) {
            return null;
        }
        if (updatedValues == null || updatedValues.isEmpty()) {
            return existing;
        }

        if (updatedValues.containsKey("name")) {
            existing.setName((String) updatedValues.get("name"));
        }
        if (updatedValues.containsKey("email")) {
            existing.setEmail((String) updatedValues.get("email"));
        }
        if (updatedValues.containsKey("phoneNumber")) {
            existing.setPhoneNumber((String) updatedValues.get("phoneNumber"));
        }
        if (updatedValues.containsKey("bio")) {
            existing.setBio((String) updatedValues.get("bio"));
        }
        if (updatedValues.containsKey("city")) {
            existing.setCity((String) updatedValues.get("city"));
        }
        if (updatedValues.containsKey("linkedInURL")) {
            existing.setLinkedInURL((String) updatedValues.get("linkedInURL"));
        }
        if (updatedValues.containsKey("githubInURL")) {
            existing.setGithubInURL((String) updatedValues.get("githubInURL"));
        }
        if (updatedValues.containsKey("yearsOfExperience")) {
            Object yoe = updatedValues.get("yearsOfExperience");
            existing.setYearsOfExperience(yoe instanceof Number n ? n.doubleValue() : null);
        }
        if (updatedValues.containsKey("skills")) {
            Object skillsObj = updatedValues.get("skills");
            if (skillsObj instanceof List<?> rawList) {
                List<Skills> parsedSkills = new ArrayList<>();
                for (Object item : rawList) {
                    Skills parsed = parseSkillObject(item);
                    if (parsed != null) {
                        parsedSkills.add(parsed);
                    }
                }
                existing.setSkills(resolveSkills(parsedSkills));
            } else if (skillsObj == null) {
                existing.setSkills(new ArrayList<>());
            }
        }

        return developerRepository.save(existing);
    }

    private List<Skills> resolveSkills(List<Skills> rawSkills) {
        List<Skills> resolved = new ArrayList<>();
        if (rawSkills == null) {
            return resolved;
        }
        for (Skills raw : rawSkills) {
            if (raw == null) {
                continue;
            }
            if (raw.getSkillId() != null) {
                Skills existing = skillsRepository.findById(raw.getSkillId()).orElse(null);
                if (existing != null) {
                    resolved.add(existing);
                    continue;
                }
            }
            if (raw.getName() != null && !raw.getName().isBlank()) {
                Skills existingByName = skillsRepository.findByNameIgnoreCase(raw.getName()).orElse(null);
                if (existingByName != null) {
                    resolved.add(existingByName);
                } else {
                    if (raw.getCategory() == null || raw.getCategory().isBlank()) {
                        raw.setCategory("General");
                    }
                    raw.setSkillId(null);
                    resolved.add(skillsRepository.save(raw));
                }
            }
        }
        return resolved;
    }

    private Skills parseSkillObject(Object item) {
        if (item instanceof Skills s) {
            return s;
        }
        if (item instanceof Map<?, ?> map) {
            Skills skill = new Skills();
            Object idObj = map.get("skillId");
            if (idObj instanceof Number n) {
                skill.setSkillId(n.longValue());
            }
            Object nameObj = map.get("name");
            if (nameObj != null) {
                skill.setName(nameObj.toString());
            }
            Object categoryObj = map.get("category");
            if (categoryObj != null) {
                skill.setCategory(categoryObj.toString());
            }
            return skill;
        }
        if (item instanceof String s && !s.isBlank()) {
            return new Skills(null, s, "General");
        }
        return null;
    }
}
