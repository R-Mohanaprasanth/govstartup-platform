package com.project.platform.service;

import java.time.Instant;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.project.platform.entity.AuditLog;
import com.project.platform.entity.User;
import com.project.platform.repository.AuditLogRepository;

@Service
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Transactional
    public void log(
            User actor,
            String actionType,
            String entityType,
            UUID entityId,
            String description) {

        if (actor == null) {
            throw new IllegalArgumentException("Audit actor is required.");
        }

        AuditLog auditLog = new AuditLog();
        auditLog.setActorUserId(actor.getId());
        auditLog.setActorName(actor.getFullName());
        auditLog.setActorEmail(actor.getEmail());
        auditLog.setActionType(actionType);
        auditLog.setEntityType(entityType);
        auditLog.setEntityId(entityId);
        auditLog.setDescription(description);

        auditLogRepository.save(auditLog);
    }

    @Transactional(readOnly = true)
    public Page<AuditLog> search(
            String search,
            String actionType,
            String entityType,
            Instant from,
            Instant to,
            int page,
            int size) {

        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException("Invalid pagination values.");
        }

        Specification<AuditLog> specification =
                (root, query, cb) -> cb.conjunction();

        if (search != null && !search.isBlank()) {
            String pattern = "%" + search.trim().toLowerCase() + "%";

            specification = specification.and((root, query, cb) ->
                    cb.or(
                            cb.like(cb.lower(root.get("actorName")), pattern),
                            cb.like(cb.lower(root.get("actorEmail")), pattern),
                            cb.like(cb.lower(root.get("description")), pattern)));
        }

        if (actionType != null && !actionType.isBlank()) {
            specification = specification.and((root, query, cb) ->
                    cb.equal(root.get("actionType"), actionType.trim().toUpperCase()));
        }

        if (entityType != null && !entityType.isBlank()) {
            specification = specification.and((root, query, cb) ->
                    cb.equal(root.get("entityType"), entityType.trim().toUpperCase()));
        }

        if (from != null) {
            specification = specification.and((root, query, cb) ->
                    cb.greaterThanOrEqualTo(root.get("createdAt"), from));
        }

        if (to != null) {
            specification = specification.and((root, query, cb) ->
                    cb.lessThanOrEqualTo(root.get("createdAt"), to));
        }

        Pageable pageable = PageRequest.of(
                page, size, Sort.by(Sort.Direction.DESC, "createdAt"));

        return auditLogRepository.findAll(specification, pageable);
    }
}