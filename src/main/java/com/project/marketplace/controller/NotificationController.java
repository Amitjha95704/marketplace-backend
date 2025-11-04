package com.project.marketplace.controller;

import com.project.marketplace.entity.Notification;
import com.project.marketplace.dto.response.MessageResponse;
import com.project.marketplace.repository.NotificationRepository;
import com.project.marketplace.security.services.UserDetailsImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import java.util.List;

//@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    @Autowired
    private NotificationRepository notificationRepository;

    @GetMapping("/unread")
    public ResponseEntity<List<Notification>> getUnreadNotifications() {
        // Current logged-in user ki details lein
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        Long userId = userDetails.getId();

        // Sirf 'unread' notifications fetch karein
        List<Notification> notifications = notificationRepository.findByUserToNotifyIdAndIsReadFalse(userId);
        
        return ResponseEntity.ok(notifications);
    }

    @PostMapping("/{id}/read")
    public ResponseEntity<?> markNotificationAsRead(@PathVariable Long id) {
        // Current user ko get karein
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        Long userId = userDetails.getId();

        // Notification fetch karein
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notification not found"));

        // Check karein ki yeh notification isi user ki hai ya nahi
        if (!notification.getUserToNotify().getId().equals(userId)) {
            // Agar nahi hai, toh unauthorized error dein
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new MessageResponse("Error: You are not authorized to read this notification."));
        }

        // Mark as read aur save karein
        notification.setRead(true);
        notificationRepository.save(notification);

        return ResponseEntity.ok(new MessageResponse("Notification marked as read."));
    }
}