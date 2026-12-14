package com.devconnect.DevConnect.service.impl;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.dto.skill.SkillDTO;
import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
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
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getAllProjects() {
        return projectRepository.findAll().stream()
                .map(ProjectResponseDTO::fromEntity)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponseDTO getProjectById(Long projectId) {
        if (projectId == null) {
            throw new BadRequestException("Project ID is required");
        }
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", projectId));
        return ProjectResponseDTO.fromEntity(project);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        List<Project> projects = (skill == null || skill.isBlank())
                ? projectRepository.findAll()
                : projectRepository.findProjectsBySkill(skill.trim());
        return projects.stream()
                .map(ProjectResponseDTO::fromEntity)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getAllDeveloperProjects(Long developerId) {
        if (developerId == null) {
            throw new BadRequestException("Developer ID is required");
        }
        if (!developerRepository.existsById(developerId)) {
            throw new ResourceNotFoundException("Developer", "id", developerId);
        }
        return projectRepository.findByOwner_Id(developerId).stream()
                .map(ProjectResponseDTO::fromEntity)
                .toList();
    }

    @Override
    @Transactional
    public ProjectResponseDTO createProject(CreateProjectRequestDTO requestDTO) {
        if (requestDTO == null) {
            throw new BadRequestException("Request body is required");
        }
        if (requestDTO.getDeveloperId() == null) {
            throw new BadRequestException("Developer ID is required");
        }
        Developer owner = developerRepository.findById(requestDTO.getDeveloperId())
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", requestDTO.getDeveloperId()));

        Project project = new Project();
        project.setOwner(owner);
        project.setTitle(trimRequired(requestDTO.getTitle(), "title"));
        project.setDescription(trimRequired(requestDTO.getDescription(), "description"));
        project.setStatus(requestDTO.getStatus() != null ? requestDTO.getStatus() : ProjectStatus.OPEN);
        project.setGithubUrl(normalizeBlankToNull(requestDTO.getGithubUrl()));
        project.setDeployedUrl(normalizeBlankToNull(requestDTO.getDeployedUrl()));
        project.setTechStack(resolveSkills(requestDTO.getTechStack()));

        Project saved = projectRepository.save(project);
        return ProjectResponseDTO.fromEntity(saved);
    }

    @Override
    @Transactional
    public ProjectResponseDTO replaceProject(Long projectId, UpdateProjectRequestDTO requestDTO) {
        if (projectId == null) {
            throw new BadRequestException("Project ID is required");
        }
        if (requestDTO == null) {
            throw new BadRequestException("Request body is required");
        }

        Project existing = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", projectId));

        if (requestDTO.getDeveloperId() != null) {
            Developer newOwner = developerRepository.findById(requestDTO.getDeveloperId())
                    .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", requestDTO.getDeveloperId()));
            existing.setOwner(newOwner);
        }
        if (requestDTO.getStatus() == null) {
            throw new BadRequestException("Field 'status' must not be null");
        }

        existing.setTitle(trimRequired(requestDTO.getTitle(), "title"));
        existing.setDescription(trimRequired(requestDTO.getDescription(), "description"));
        existing.setStatus(requestDTO.getStatus());
        existing.setGithubUrl(normalizeBlankToNull(requestDTO.getGithubUrl()));
        existing.setDeployedUrl(normalizeBlankToNull(requestDTO.getDeployedUrl()));
        existing.setTechStack(resolveSkills(requestDTO.getTechStack()));

        Project saved = projectRepository.save(existing);
        return ProjectResponseDTO.fromEntity(saved);
    }

    @Override
    @Transactional
    public ProjectResponseDTO updateProject(Long projectId, PatchProjectRequestDTO requestDTO) {
        if (projectId == null) {
            throw new BadRequestException("Project ID is required");
        }
        Project existing = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", projectId));

        if (requestDTO == null) {
            return ProjectResponseDTO.fromEntity(existing);
        }

        if (requestDTO.isDeveloperIdProvided()) {
            if (requestDTO.getDeveloperId() == null) {
                throw new BadRequestException("Field 'developerId' must not be null");
            }
            Developer newOwner = developerRepository.findById(requestDTO.getDeveloperId())
                    .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", requestDTO.getDeveloperId()));
            existing.setOwner(newOwner);
        }
        if (requestDTO.isTitleProvided()) {
            existing.setTitle(trimRequired(requestDTO.getTitle(), "title"));
        }
        if (requestDTO.isDescriptionProvided()) {
            existing.setDescription(trimRequired(requestDTO.getDescription(), "description"));
        }
        if (requestDTO.isStatusProvided()) {
            if (requestDTO.getStatus() == null) {
                throw new BadRequestException("Field 'status' must not be null");
            }
            existing.setStatus(requestDTO.getStatus());
        }
        if (requestDTO.isGithubUrlProvided()) {
            existing.setGithubUrl(normalizeBlankToNull(requestDTO.getGithubUrl()));
        }
        if (requestDTO.isDeployedUrlProvided()) {
            existing.setDeployedUrl(normalizeBlankToNull(requestDTO.getDeployedUrl()));
        }
        if (requestDTO.isTechStackProvided()) {
            existing.setTechStack(resolveSkills(requestDTO.getTechStack()));
        }

        Project saved = projectRepository.save(existing);
        return ProjectResponseDTO.fromEntity(saved);
    }

    @Override
    @Transactional
    public ProjectResponseDTO deleteProject(Long projectId) {
        if (projectId == null) {
            throw new BadRequestException("Project ID is required");
        }
        Project existing = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", projectId));
        ProjectResponseDTO responseDTO = ProjectResponseDTO.fromEntity(existing);
        projectRepository.delete(existing);
        return responseDTO;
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
                throw new BadRequestException("Each skill in techStack must specify either skillId or a non-blank name");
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
