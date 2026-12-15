package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.Project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.Project.PatchProjectRequest;
import com.devconnect.DevConnect.dto.Project.ProjectResponse;
import com.devconnect.DevConnect.dto.Project.UpdateProjectRequest;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectMemberRole;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@Transactional
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final EntityManager entityManager;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                              DeveloperRepository developerRepository,
                              EntityManager entityManager) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.entityManager = entityManager;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getAllProjects() {
        return projectRepository.findAll().stream()
                .map(ProjectResponse::fromEntity)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ProjectResponse> getProjectById(Long projectId) {
        return projectRepository.findById(projectId)
                .map(ProjectResponse::fromEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectsBySkill(String skill) {
        return projectRepository.findBySkillOrTechStack(skill).stream()
                .map(ProjectResponse::fromEntity)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectsByDeveloperId(Long developerId) {
        return projectRepository.findByDeveloperInvolvement(developerId).stream()
                .map(ProjectResponse::fromEntity)
                .toList();
    }

    @Override
    public Optional<ProjectResponse> createProject(CreateProjectRequest request) {
        Optional<Developer> ownerOpt = developerRepository.findById(request.getOwnerId());
        if (ownerOpt.isEmpty()) {
            return Optional.empty();
        }

        Project project = new Project();
        project.setProjectTitle(request.getProjectTitle());
        project.setProjectDescription(request.getProjectDescription());
        project.setOwner(ownerOpt.get());
        project.setGithubUrl(request.getGithubUrl());
        project.setSkills(resolveSkills(request.getSkills()));

        syncMembers(project, ownerOpt.get(), request.getMemberIds());

        Project saved = projectRepository.saveAndFlush(project);
        return Optional.of(ProjectResponse.fromEntity(saved));
    }

    @Override
    public Optional<ProjectResponse> replaceProject(Long projectId, UpdateProjectRequest request) {
        Optional<Developer> ownerOpt = developerRepository.findById(request.getOwnerId());
        if (ownerOpt.isEmpty()) {
            return Optional.empty();
        }

        return projectRepository.findById(projectId).map(existing -> {
            existing.setProjectTitle(request.getProjectTitle());
            existing.setProjectDescription(request.getProjectDescription());
            existing.setOwner(ownerOpt.get());
            existing.setGithubUrl(request.getGithubUrl());
            existing.setSkills(resolveSkills(request.getSkills()));

            syncMembers(existing, ownerOpt.get(), request.getMemberIds());

            Project saved = projectRepository.saveAndFlush(existing);
            return ProjectResponse.fromEntity(saved);
        });
    }

    @Override
    public Optional<ProjectResponse> updateProject(Long projectId, PatchProjectRequest request) {
        return projectRepository.findById(projectId).flatMap(existing -> {
            Developer effectiveOwner = existing.getOwner();
            if (request.getOwnerId() != null) {
                Optional<Developer> ownerOpt = developerRepository.findById(request.getOwnerId());
                if (ownerOpt.isEmpty()) {
                    return Optional.empty();
                }
                effectiveOwner = ownerOpt.get();
                existing.setOwner(effectiveOwner);
            }
            if (request.getProjectTitle() != null) {
                existing.setProjectTitle(request.getProjectTitle());
            }
            if (request.getProjectDescription() != null) {
                existing.setProjectDescription(request.getProjectDescription());
            }
            if (request.getGithubUrl() != null) {
                existing.setGithubUrl(request.getGithubUrl());
            }
            if (request.getSkills() != null) {
                existing.setSkills(resolveSkills(request.getSkills()));
            }
            if (request.getMemberIds() != null) {
                syncMembers(existing, effectiveOwner, request.getMemberIds());
            }

            Project saved = projectRepository.saveAndFlush(existing);
            return Optional.of(ProjectResponse.fromEntity(saved));
        });
    }

    private List<Skill> resolveSkills(List<String> skillNames) {
        List<Skill> result = new ArrayList<>();
        if (skillNames == null) {
            return result;
        }
        Set<String> seen = new LinkedHashSet<>();
        for (String rawName : skillNames) {
            if (rawName == null) {
                continue;
            }
            String trimmed = rawName.trim();
            if (!trimmed.isEmpty() && seen.add(trimmed.toLowerCase())) {
                List<Skill> matches = entityManager.createQuery(
                                "SELECT s FROM Skill s WHERE LOWER(s.name) = LOWER(:name)",
                                Skill.class)
                        .setParameter("name", trimmed)
                        .setMaxResults(1)
                        .getResultList();

                Skill skill;
                if (!matches.isEmpty()) {
                    skill = matches.get(0);
                } else {
                    skill = new Skill();
                    skill.setName(trimmed);
                    entityManager.persist(skill);
                }
                result.add(skill);
            }
        }
        return result;
    }

    private void syncMembers(Project project, Developer owner, List<Long> memberIds) {
        Set<Long> targetIds = new LinkedHashSet<>();
        if (memberIds != null) {
            for (Long id : memberIds) {
                if (id != null) {
                    targetIds.add(id);
                }
            }
        }

        if (!project.getMembers().isEmpty()) {
            project.getMembers().clear();
            entityManager.flush();
        }

        for (Long devId : targetIds) {
            developerRepository.findById(devId).ifPresent(dev -> {
                ProjectMember member = new ProjectMember();
                member.setProject(project);
                member.setDeveloper(dev);
                member.setRole(dev.getId().equals(owner.getId())
                        ? ProjectMemberRole.ADMIN
                        : ProjectMemberRole.MEMBER);
                project.getMembers().add(member);
            });
        }
    }
}
