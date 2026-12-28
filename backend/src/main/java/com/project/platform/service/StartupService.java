package com.project.platform.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.project.platform.entity.Startup;
import com.project.platform.repository.StartupRepository;

@Service
@Transactional(readOnly = true)
public class StartupService {

    private final StartupRepository startupRepository;

    public StartupService(StartupRepository startupRepository) {
        this.startupRepository = startupRepository;
    }

    public Optional<Startup> findById(UUID id) {
        return startupRepository.findById(id);
    }

    public Optional<Startup> findByUserId(UUID userId) {
        return startupRepository.findByUserId(userId);
    }

    public Optional<Startup> findByRegistrationNumber(String registrationNumber) {
        return startupRepository.findByRegistrationNumber(registrationNumber);
    }

    public boolean existsByUserId(UUID userId) {
        return startupRepository.existsByUserId(userId);
    }

    public boolean registrationNumberExistsForAnother(
            String registrationNumber, UUID startupId) {
        return startupRepository.existsByRegistrationNumberAndIdNot(
                registrationNumber, startupId);
    }

    public boolean dpiitNumberExistsForAnother(
            String dpiitNumber, UUID startupId) {
        return dpiitNumber != null && !dpiitNumber.isBlank()
                && startupRepository.existsByDpiitNumberAndIdNot(
                        dpiitNumber, startupId);
    }

    public List<Startup> findAll() {
        return startupRepository.findAll();
    }

    public List<Startup> findByVerificationStatus(String status) {
        return startupRepository.findByVerificationStatus(status);
    }

    public long countByVerificationStatus(String status) {
        return startupRepository.countByVerificationStatus(status);
    }

    @Transactional
    public Startup save(Startup startup) {
        return startupRepository.save(startup);
    }
}
