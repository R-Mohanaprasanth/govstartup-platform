package com.project.platform.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.project.platform.entity.StartupProduct;
import com.project.platform.repository.StartupProductRepository;

@Service
@Transactional(readOnly = true)
public class StartupProductService {

    private final StartupProductRepository productRepository;

    public StartupProductService(StartupProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<StartupProduct> findByStartupId(UUID startupId) {
        return productRepository.findByStartupId(startupId);
    }

    public List<StartupProduct> findByStage(String stage) {
        return productRepository.findByStage(stage.toUpperCase());
    }

    @Transactional
    public StartupProduct save(StartupProduct product) {
        return productRepository.save(product);
    }
}