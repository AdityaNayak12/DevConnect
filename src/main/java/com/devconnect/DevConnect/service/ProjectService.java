package com.devconnect.DevConnect.service;

import java.util.List;
import java.util.Map;

import com.devconnect.DevConnect.model.Project;

public interface ProjectService {

    List<Project> getAllProjects();

    Project getProjectById(Long projectId);

    List<Project> getProjectsBySkill(String skill);

    List<Project> getAllDeveloperProjects(Long developerId);

    Project createProject(Project newProject);

    Project replaceProject(Long projectId, Project newProject);

    Project updateProject(Long projectId, Map<String, Object> updatedValues);

    Project deleteProject(Long projectId);

}
