package com.devconnect.DevConnect.service;

import java.util.List;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;

public interface ProjectService {

    List<ProjectResponseDTO> getAllProjects();

    ProjectResponseDTO getProjectById(Long projectId);

    List<ProjectResponseDTO> getProjectsBySkill(String skill);

    List<ProjectResponseDTO> getAllDeveloperProjects(Long developerId);

    ProjectResponseDTO createProject(CreateProjectRequestDTO requestDTO);

    ProjectResponseDTO replaceProject(Long projectId, UpdateProjectRequestDTO requestDTO);

    ProjectResponseDTO updateProject(Long projectId, PatchProjectRequestDTO requestDTO);

    ProjectResponseDTO deleteProject(Long projectId);

}
