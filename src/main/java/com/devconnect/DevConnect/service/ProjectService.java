package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.Project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.Project.PatchProjectRequest;
import com.devconnect.DevConnect.dto.Project.ProjectResponse;
import com.devconnect.DevConnect.dto.Project.UpdateProjectRequest;

import java.util.List;
import java.util.Optional;

public interface ProjectService {

    List<ProjectResponse> getAllProjects();

    Optional<ProjectResponse> getProjectById(Long projectId);

    List<ProjectResponse> getProjectsBySkill(String skill);

    List<ProjectResponse> getProjectsByDeveloperId(Long developerId);

    Optional<ProjectResponse> createProject(CreateProjectRequest request);

    Optional<ProjectResponse> replaceProject(Long projectId, UpdateProjectRequest request);

    Optional<ProjectResponse> updateProject(Long projectId, PatchProjectRequest request);
}
