package com.project.platform.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.project.platform.entity.Startup;

public interface StartupRepository extends JpaRepository<Startup, UUID> {

    Optional<Startup> findByUserId(UUID userId);

    boolean existsByUserId(UUID userId);

    Optional<Startup> findByRegistrationNumber(String registrationNumber);

    Optional<Startup> findByDpiitNumber(String dpiitNumber);

    List<Startup> findByVerificationStatus(String verificationStatus);

    List<Startup> findByVerificationStatusAndUser_EnabledTrue(String verificationStatus);

    long countByVerificationStatus(String verificationStatus);

    boolean existsByRegistrationNumberAndIdNot(String registrationNumber, UUID id);

    boolean existsByDpiitNumberAndIdNot(String dpiitNumber, UUID id);
}
