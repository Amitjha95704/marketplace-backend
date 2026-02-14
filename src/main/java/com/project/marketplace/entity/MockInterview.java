package com.project.marketplace.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "mock_interviews")
@Data
@NoArgsConstructor
public class MockInterview {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    private String domain; // e.g., "Java Backend", "React Frontend"
    
    private int currentRound; // 1, 2, or 3
    private int questionCount; // Total questions asked so far
    private boolean isCompleted;
    
    // Anti-Cheat Stats
    private int tabSwitchCount;
    private boolean isTerminated; // If cheated too much

    @ElementCollection
    @Column(columnDefinition = "TEXT")
    private List<String> chatHistory = new ArrayList<>(); // AI and User chat logs

    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        currentRound = 1;
        questionCount = 0;
        tabSwitchCount = 0;
        isTerminated = false;
        isCompleted = false;
    }
}