package com.devconnect.DevConnect.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository) {
        this.developerRepository = developerRepository;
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
    public Developer addDeveloper(Developer newDeveloper) {
        if (newDeveloper == null) {
            return null;
        }
        if (developerRepository.existsByEmailOrPhoneNumber(newDeveloper.getEmail(), newDeveloper.getPhoneNumber())) {
            return null;
        }
        newDeveloper.setId(null);
        return developerRepository.save(newDeveloper);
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
        existing.setSkills(newDeveloper.getSkills());
        existing.setLinkedInURL(newDeveloper.getLinkedInURL());
        existing.setGithubInURL(newDeveloper.getGithubInURL());
        existing.setYearsOfExperience(newDeveloper.getYearsOfExperience());

        return developerRepository.save(existing);
    }

    @Override
    @SuppressWarnings("unchecked")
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
                List<String> skills = new ArrayList<>();
                for (Object item : rawList) {
                    if (item != null) {
                        skills.add(item.toString());
                    }
                }
                existing.setSkills(skills);
            } else if (skillsObj == null) {
                existing.setSkills(new ArrayList<>());
            }
        }

        return developerRepository.save(existing);
    }
}
