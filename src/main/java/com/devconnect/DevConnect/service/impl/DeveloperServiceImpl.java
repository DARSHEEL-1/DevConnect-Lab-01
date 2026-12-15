package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequest;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository) {
        this.developerRepository = developerRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getAllDevelopers() {
        return developerRepository.findAll().stream()
                .map(DeveloperResponse::fromEntity)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DeveloperResponse> getDeveloperById(Long id) {
        return developerRepository.findById(id)
                .map(DeveloperResponse::fromEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getDeveloperBySkill(String skill) {
        return developerRepository.getDeveloperBySkill(skill).stream()
                .map(DeveloperResponse::fromEntity)
                .toList();
    }

    @Override
    public Optional<DeveloperResponse> createDeveloper(CreateDeveloperRequest request) {
        if (developerRepository.findByEmailOrPhoneNumber(request.getEmail(), request.getPhoneNumber()).isPresent()) {
            return Optional.empty();
        }

        Developer developer = new Developer();
        developer.setName(request.getName());
        developer.setEmail(request.getEmail());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setBio(request.getBio());
        developer.setYearsOfExperience(
                request.getYearsOfExperience() != null ? request.getYearsOfExperience().doubleValue() : null
        );
        developer.setGithubInURL(request.getGithubUrl());
        developer.setLinkedInURL(request.getLinkedInUrl());

        Developer saved = developerRepository.save(developer);
        return Optional.of(DeveloperResponse.fromEntity(saved));
    }

    @Override
    public Optional<DeveloperResponse> replaceDeveloper(Long id, UpdateDeveloperRequest request) {
        return developerRepository.findById(id).map(existing -> {
            existing.setName(request.getName());
            existing.setEmail(request.getEmail());
            existing.setPhoneNumber(request.getPhoneNumber());
            existing.setBio(request.getBio());
            existing.setCity(request.getCity());
            existing.setYearsOfExperience(request.getYearsOfExperience());
            existing.setGithubInURL(request.getGithubUrl());
            existing.setLinkedInURL(request.getLinkedInUrl());
            return DeveloperResponse.fromEntity(developerRepository.save(existing));
        });
    }

    @Override
    public Optional<DeveloperResponse> updateDeveloper(Long id, PatchDeveloperRequest request) {
        return developerRepository.findById(id).map(existing -> {
            if (request.getName() != null) existing.setName(request.getName());
            if (request.getEmail() != null) existing.setEmail(request.getEmail());
            if (request.getPhoneNumber() != null) existing.setPhoneNumber(request.getPhoneNumber());
            if (request.getBio() != null) existing.setBio(request.getBio());
            if (request.getCity() != null) existing.setCity(request.getCity());
            if (request.getYearsOfExperience() != null) existing.setYearsOfExperience(request.getYearsOfExperience());
            if (request.getGithubUrl() != null) existing.setGithubInURL(request.getGithubUrl());
            if (request.getLinkedInUrl() != null) existing.setLinkedInURL(request.getLinkedInUrl());
            return DeveloperResponse.fromEntity(developerRepository.save(existing));
        });
    }
}
