package com.project.platform.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.project.platform.entity.Notification;

public interface NotificationRepository extends JpaRepository<Notification, UUID> {

    List<Notification> findByUserIdOrderByCreatedAtDesc(UUID userId);

    Optional<Notification> findByIdAndUserId(UUID id, UUID userId);

    long countByUserIdAndReadFalse(UUID userId);

    @Modifying
    @Query("""
            UPDATE Notification n
            SET n.read = true, n.readAt = CURRENT_TIMESTAMP
            WHERE n.userId = :userId AND n.read = false
            """)
    int markAllAsRead(@Param("userId") UUID userId);

    void deleteByIdAndUserId(UUID id, UUID userId);
}
