package com.project.marketplace.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.Instant;

@Entity
@Table(name = "applications")
@Data
@NoArgsConstructor
public class Application {
    
    public enum ApplicationStatus {
        PENDING,
        VIEWED,
        ACCEPTED,
        REJECTED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER) // EAGER
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @ManyToOne(fetch = FetchType.EAGER) // EAGER
    @JoinColumn(name = "developer_id", nullable = false)
    private Developer developer;

    
 // --- NAYE FIELDS ---
    @NotBlank
    private String contactEmail;

    @NotBlank
    private String contactPhone;
    // --- END NAYE FIELDS ---
    
    @NotBlank
    @Column(columnDefinition = "TEXT")
    private String developerInfoMessage; // Developer ka message

    private String applicationResumePath; // Resume ka path

    @Enumerated(EnumType.STRING)
    private ApplicationStatus status;

    private Instant appliedAt;

    @PrePersist
    protected void onApply() {
        appliedAt = Instant.now();
        status = ApplicationStatus.PENDING;
    }
}