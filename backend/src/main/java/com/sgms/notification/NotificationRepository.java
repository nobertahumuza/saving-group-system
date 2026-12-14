package com.sgms.notification;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<Notification> findByMemberIdOrderByCreatedAtDesc(Long memberId);
    long countByUserIdAndReadFalse(Long userId);
}
