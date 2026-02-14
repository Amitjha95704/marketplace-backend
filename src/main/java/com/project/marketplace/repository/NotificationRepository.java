package com.project.marketplace.repository;

import com.project.marketplace.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    // User ke saare unread notifications fetch karna
    List<Notification> findByUserToNotifyIdAndIsReadFalse(Long userId);
    
    // --- NEW METHOD ---
    // User ke saare notifications delete karne ke liye
    @Modifying
    @Transactional
    void deleteByUserToNotifyId(Long userId);
}