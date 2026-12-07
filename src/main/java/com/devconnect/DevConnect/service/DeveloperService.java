package com.devconnect.DevConnect.service;
import java.util.List;
import java.util.Map;

import com.devconnect.DevConnect.model.Developer;
public interface DeveloperService {
    public List<Developer> getAllDevelopers();

    public Developer getDeveloperById(Long developerId);

    public List<Developer> getDevelopersBySkills(String skill);

    public Developer addDeveloper(Developer newDeveloper);

    public Developer replaceDeveloper(Long developerId, Developer newDeveloper);

    public Developer updateDeveloper(Long developerId, Map<String, Object> updatedValues);
	
}