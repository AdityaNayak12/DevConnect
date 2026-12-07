package com.devconnect.DevConnect.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Service;

import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.service.DeveloperService;
import com.devconnect.DevConnect.service.ProjectService;

@Service
public class ProjectServiceImpl implements ProjectService {

    // In-memory Map
    private final Map<Long, Project> projectStore = new ConcurrentHashMap<>();
    private final AtomicLong idCounter = new AtomicLong(1);
    private final DeveloperService developerService;

    public ProjectServiceImpl(DeveloperService developerService) {
        this.developerService = developerService;
    }

    @Override
    public ArrayList<Project> getAllProjects() {
        return new ArrayList<>(projectStore.values());
    }

    @Override
    public Project getProjectById(Long projectId) {
        if (projectId == null) {
            return null;
        }
        return projectStore.get(projectId);
    }

    @Override
    public ArrayList<Project> getProjectsBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            return new ArrayList<>(projectStore.values());
        }
        ArrayList<Project> matchingProjects = new ArrayList<>();
        for (Project project : projectStore.values()) {
            if (project.getTechStack() != null) {
                for (String stack : project.getTechStack()) {
                    if (stack != null && stack.equalsIgnoreCase(skill)) {
                        matchingProjects.add(project);
                        break;
                    }
                }
            }
        }
        return matchingProjects;
    }

    @Override
    public ArrayList<Project> getAllDeveloperProjects(Long developerId) {
        if (developerId == null || developerService.getDeveloperById(developerId) == null) {
            return null;
        }
        ArrayList<Project> developerProjects = new ArrayList<>();
        for (Project project : projectStore.values()) {
            if (developerId.equals(project.getDeveloperId())) {
                developerProjects.add(project);
            }
        }
        return developerProjects;
    }

    @Override
    public Project createProject(Project newProject) {
        if (newProject == null
                || newProject.getDeveloperId() == null
                || developerService.getDeveloperById(newProject.getDeveloperId()) == null) {
            return null;
        }
        newProject.setId(idCounter.getAndIncrement());
        projectStore.put(newProject.getId(), newProject);
        return newProject;
    }

    @Override
    public Project replaceProject(Long projectId, Project newProject) {
        if (projectId == null || newProject == null || !projectStore.containsKey(projectId)) {
            return null;
        }
        if (newProject.getDeveloperId() != null
                && developerService.getDeveloperById(newProject.getDeveloperId()) == null) {
            return null;
        }
        newProject.setId(projectId);
        projectStore.put(projectId, newProject);
        return newProject;
    }

    @Override
    public Project updateProject(Long projectId, Map<String, Object> updatedValues) {
        if (projectId == null) {
            return null;
        }
        Project existing = projectStore.get(projectId);
        if (existing == null) {
            return null;
        }
        if (updatedValues == null || updatedValues.isEmpty()) {
            return existing;
        }

        if (updatedValues.containsKey("developerId")) {
            Object devIdObj = updatedValues.get("developerId");
            Long newDevId = (devIdObj instanceof Number n) ? n.longValue() : null;
            if (newDevId == null || developerService.getDeveloperById(newDevId) == null) {
                return null;
            }
            existing.setDeveloperId(newDevId);
        }
        if (updatedValues.containsKey("title")) {
            existing.setTitle((String) updatedValues.get("title"));
        }
        if (updatedValues.containsKey("description")) {
            existing.setDescription((String) updatedValues.get("description"));
        }
        if (updatedValues.containsKey("githubUrl")) {
            existing.setGithubUrl((String) updatedValues.get("githubUrl"));
        }
        if (updatedValues.containsKey("deployedUrl")) {
            existing.setDeployedUrl((String) updatedValues.get("deployedUrl"));
        }
        if (updatedValues.containsKey("techStack")) {
            Object stackObj = updatedValues.get("techStack");
            if (stackObj instanceof List<?> rawList) {
                ArrayList<String> techStack = new ArrayList<>();
                for (Object item : rawList) {
                    if (item != null) {
                        techStack.add(item.toString());
                    }
                }
                existing.setTechStack(techStack);
            } else if (stackObj == null) {
                existing.setTechStack(null);
            }
        }

        return existing;
    }

    @Override
    public Project deleteProject(Long projectId) {
        if (projectId == null) {
            return null;
        }
        return projectStore.remove(projectId);
    }
}
