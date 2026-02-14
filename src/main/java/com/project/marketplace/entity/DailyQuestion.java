package com.project.marketplace.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Entity
@Table(name = "daily_questions")
@Data
@NoArgsConstructor
public class DailyQuestion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;           // e.g., "Reverse a Linked List"
    
    @Column(columnDefinition = "TEXT")
    private String problemLink;     // Link to LeetCode/GFG
    
    private String difficulty;      // "Easy", "Medium", "Hard"
    private LocalDate dateAdded;    // Today's date

    @PrePersist
    protected void onCreate() {
        dateAdded = LocalDate.now();
    }
}