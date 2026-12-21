package com.project.platform.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.project.platform.entity.StartupTechnology;
import com.project.platform.repository.StartupTechnologyRepository;

@Service
@Transactional(readOnly = true)
public class StartupTechnologyService {

    private final StartupTechnologyRepository technologyRepository;

    public StartupTechnologyService(StartupTechnologyRepository technologyRepository) {
        this.technologyRepository = technologyRepository;
    }

    public List<StartupTechnology> findByStartupId(UUID startupId) {
        return technologyRepository.findByStartupId(startupId);
    }

    public List<StartupTechnology> findByTechnologyName(String name) {
        return technologyRepository.findByTechnologyNameIgnoreCase(name);
    }

    @Transactional
    public StartupTechnology save(StartupTechnology technology) {
        return technologyRepository.save(technology);
    }
}