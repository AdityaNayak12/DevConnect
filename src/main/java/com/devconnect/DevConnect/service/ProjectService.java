package com.devconnect.DevConnect.service;

import java.util.ArrayList;
import java.util.Map;

import com.devconnect.DevConnect.model.Project;

public interface ProjectService {

    ArrayList<Project> getAllProjects();

    Project getProjectById(Long projectId);

    ArrayList<Project> getProjectsBySkill(String skill);

    ArrayList<Project> getAllDeveloperProjects(Long developerId);

    Project createProject(Project newProject);

    Project replaceProject(Long projectId, Project newProject);

    Project updateProject(Long projectId, Map<String, Object> updatedValues);

    Project deleteProject(Long projectId);

}
