package com.devconnect.DevConnect.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectStatus;
import com.devconnect.DevConnect.model.Skills;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.repository.SkillsRepository;
import com.devconnect.DevConnect.service.ProjectService;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillsRepository skillsRepository;

    public ProjectServiceImpl(
            ProjectRepository projectRepository,
            DeveloperRepository developerRepository,
            SkillsRepository skillsRepository) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillsRepository = skillsRepository;
    }

    @Override
    public List<Project> getAllProjects() {
        return projectRepository.findAll();
    }

    @Override
    public Project getProjectById(Long projectId) {
        if (projectId == null) {
            return null;
        }
        return projectRepository.findById(projectId).orElse(null);
    }

    @Override
    public List<Project> getProjectsBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            return projectRepository.findAll();
        }
        return projectRepository.findProjectsBySkill(skill);
    }

    @Override
    public List<Project> getAllDeveloperProjects(Long developerId) {
        if (developerId == null || !developerRepository.existsById(developerId)) {
            return null;
        }
        return projectRepository.findByOwner_Id(developerId);
    }

    @Override
    public Project createProject(Project newProject) {
        if (newProject == null || newProject.getDeveloperId() == null) {
            return null;
        }
        Developer owner = developerRepository.findById(newProject.getDeveloperId()).orElse(null);
        if (owner == null) {
            return null;
        }
        newProject.setId(null);
        newProject.setOwner(owner);
        if (newProject.getStatus() == null) {
            newProject.setStatus(ProjectStatus.OPEN);
        }
        newProject.setTechStack(resolveSkills(newProject.getTechStack()));
        return projectRepository.save(newProject);
    }

    @Override
    public Project replaceProject(Long projectId, Project newProject) {
        if (projectId == null || newProject == null) {
            return null;
        }
        Project existing = projectRepository.findById(projectId).orElse(null);
        if (existing == null) {
            return null;
        }
        if (newProject.getDeveloperId() != null) {
            Developer newOwner = developerRepository.findById(newProject.getDeveloperId()).orElse(null);
            if (newOwner == null) {
                return null;
            }
            existing.setOwner(newOwner);
        }
        existing.setTitle(newProject.getTitle());
        existing.setDescription(newProject.getDescription());
        existing.setStatus(newProject.getStatus() != null ? newProject.getStatus() : existing.getStatus());
        existing.setGithubUrl(newProject.getGithubUrl());
        existing.setDeployedUrl(newProject.getDeployedUrl());
        existing.setTechStack(resolveSkills(newProject.getTechStack()));
        return projectRepository.save(existing);
    }

    @Override
    public Project updateProject(Long projectId, Map<String, Object> updatedValues) {
        if (projectId == null) {
            return null;
        }
        Project existing = projectRepository.findById(projectId).orElse(null);
        if (existing == null) {
            return null;
        }
        if (updatedValues == null || updatedValues.isEmpty()) {
            return existing;
        }

        if (updatedValues.containsKey("developerId")) {
            Object devIdObj = updatedValues.get("developerId");
            Long newDevId = (devIdObj instanceof Number n) ? n.longValue() : null;
            if (newDevId == null) {
                return null;
            }
            Developer newOwner = developerRepository.findById(newDevId).orElse(null);
            if (newOwner == null) {
                return null;
            }
            existing.setOwner(newOwner);
        }
        if (updatedValues.containsKey("title")) {
            existing.setTitle((String) updatedValues.get("title"));
        }
        if (updatedValues.containsKey("description")) {
            existing.setDescription((String) updatedValues.get("description"));
        }
        if (updatedValues.containsKey("status")) {
            Object statusObj = updatedValues.get("status");
            if (statusObj != null) {
                existing.setStatus(ProjectStatus.valueOf(statusObj.toString().toUpperCase()));
            }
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
                List<Skills> parsedSkills = new ArrayList<>();
                for (Object item : rawList) {
                    Skills parsed = parseSkillObject(item);
                    if (parsed != null) {
                        parsedSkills.add(parsed);
                    }
                }
                existing.setTechStack(resolveSkills(parsedSkills));
            } else if (stackObj == null) {
                existing.setTechStack(new ArrayList<>());
            }
        }

        return projectRepository.save(existing);
    }

    @Override
    public Project deleteProject(Long projectId) {
        if (projectId == null) {
            return null;
        }
        Project existing = projectRepository.findById(projectId).orElse(null);
        if (existing == null) {
            return null;
        }
        projectRepository.delete(existing);
        return existing;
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
