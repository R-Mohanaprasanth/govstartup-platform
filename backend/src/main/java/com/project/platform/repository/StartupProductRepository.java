package com.project.platform.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.project.platform.entity.StartupProduct;

public interface StartupProductRepository
        extends JpaRepository<StartupProduct, UUID> {

    List<StartupProduct> findByStartupId(UUID startupId);

    List<StartupProduct> findByStage(String stage);

    List<StartupProduct> findByStartup_VerificationStatus(String verificationStatus);
}