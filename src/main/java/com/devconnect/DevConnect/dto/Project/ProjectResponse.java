package com.devconnect.DevConnect.dto.Project;

import com.devconnect.DevConnect.model.Project;

import java.time.LocalDateTime;
import java.util.List;

public class ProjectResponse {

    private Long projectId;
    private String projectTitle;
    private String projectDescription;
    private Long ownerId;
    private String ownerName;
    private List<String> skills;
    private List<String> techStack;
    private List<Long> memberIds;
    private String githubUrl;
    private LocalDateTime projectCreatedAt;

    public ProjectResponse() {
    }

    public static ProjectResponse fromEntity(Project project) {
        if (project == null) {
            return null;
        }
        ProjectResponse response = new ProjectResponse();
        response.setProjectId(project.getProjectId());
        response.setProjectTitle(project.getProjectTitle());
        response.setProjectDescription(project.getProjectDescription());
        response.setGithubUrl(project.getGitHubUrl());
        response.setProjectCreatedAt(project.getProjectCreatedAt());

        if (project.getProjectOwner() != null) {
            response.setOwnerId(project.getProjectOwner().getId());
            response.setOwnerName(project.getProjectOwner().getName());
        }
        if (project.getSkills() != null) {
            response.setSkills(List.copyOf(project.getSkills()));
        }
        if (project.getTechStack() != null) {
            response.setTechStack(
                    project.getTechStack().stream()
                            .map(skill -> skill.getName())
                            .toList()
            );
        }
        if (project.getMembers() != null && !project.getMembers().isEmpty()) {
            response.setMemberIds(
                    project.getMembers().stream()
                            .filter(m -> m.getDeveloper() != null && m.getDeveloper().getId() != null)
                            .map(m -> m.getDeveloper().getId())
                            .toList()
            );
        } else if (project.getMemberIds() != null) {
            response.setMemberIds(List.copyOf(project.getMemberIds()));
        } else {
            response.setMemberIds(List.of());
        }
        return response;
    }

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
    }

    public String getProjectDescription() {
        return projectDescription;
    }

    public void setProjectDescription(String projectDescription) {
        this.projectDescription = projectDescription;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
    }

    public List<String> getTechStack() {
        return techStack;
    }

    public void setTechStack(List<String> techStack) {
        this.techStack = techStack;
    }

    public List<Long> getMemberIds() {
        return memberIds;
    }

    public void setMemberIds(List<Long> memberIds) {
        this.memberIds = memberIds;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }

    public LocalDateTime getProjectCreatedAt() {
        return projectCreatedAt;
    }

    public void setProjectCreatedAt(LocalDateTime projectCreatedAt) {
        this.projectCreatedAt = projectCreatedAt;
    }
}
