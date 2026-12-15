package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.stereotype.Service;

import javax.swing.text.html.Option;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository) {
        this.developerRepository = developerRepository;
    }

    @Override
    public List<Developer> getAllDevelopers() {
        return developerRepository.findAll();
    }

    @Override
    public Optional<DeveloperResponse> getDeveloperById(Long id) {
        Optional<Developer> developer = developerRepository.findById(id);

        // Create DeveloperResponseDTO from Developer Entity.
        DeveloperResponse developerResponse = new DeveloperResponse();

        return Optional.of(developerResponse);
    }

    @Override
    public List<Developer> getDeveloperBySkill(String skill) {
        return developerRepository.getDeveloperBySkill(skill);
    }

    @Override
    public Developer createDeveloper(CreateDeveloperRequest request) {

        if(developerRepository.findByEmailORPhoneNumber(
                request.getEmail(), request.getPhoneNumber()).isPresent()) {
            return null;
        }

        Developer developer = new Developer();
        developer.setEmail(request.getEmail());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setBio(request.getBio());
        // Set the remaining values

        return developerRepository.save(developer);
    }

    @Override
    public Developer replaceDeveloper(Long id, Developer developer) {
        if(!developerStore.containsKey(id)) {
            return null;
        }
        developerStore.remove(id);
        developerStore.put(id, developer);

        return developer;
    }

    @Override
    public Developer updateDeveloper(Long id, Map<String, Object> updates) {
        if(!developerStore.containsKey(id)) {
            return new Developer();
        }


    }

    public Developer updateDeveloperName(Long id, String name) {

    }

    public Developer updateDeveloperEmail(Long id, String email) {

    }

}
