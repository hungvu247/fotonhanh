package com.fotonhanh.repository;

import com.fotonhanh.entity.NotificationEntity;
import com.fotonhanh.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<NotificationEntity, Long> {
    List<NotificationEntity> findByUserOrderByCreatedAtDesc(UserEntity user);
    boolean existsByTypeAndReferenceId(NotificationEntity.NotificationType type, Long referenceId);
}
