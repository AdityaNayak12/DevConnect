package com.devconnect.DevConnect.service;

import java.util.List;
import java.util.Map;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.model.Developer;

public interface DeveloperService {

    List<Developer> getAllDevelopers();

    Developer getDeveloperById(Long developerId);

    List<Developer> getDevelopersBySkills(String skill);

    DeveloperResponseDTO addDeveloper(CreateDeveloperRequestDTO requestDTO);

    Developer replaceDeveloper(Long developerId, Developer newDeveloper);

    Developer updateDeveloper(Long developerId, Map<String, Object> updatedValues);

}
