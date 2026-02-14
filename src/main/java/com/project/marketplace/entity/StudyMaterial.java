package com.project.marketplace.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "study_materials")
@Data
@NoArgsConstructor
public class StudyMaterial {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;       // e.g., "OS Short Notes", "Striver SDE Sheet"
    private String subject;     // e.g., "Operating Systems", "DSA", "Aptitude"
    private String type;        // "PDF", "LINK"
    
    @Column(columnDefinition = "TEXT")
    private String contentUrl;  // Link to file or website

    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}