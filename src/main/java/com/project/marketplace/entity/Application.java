//package com.project.marketplace.entity;
//
//import jakarta.persistence.*;
//import jakarta.validation.constraints.NotBlank;
//import lombok.Data;
//import lombok.NoArgsConstructor;
//import java.time.Instant;
//
//@Entity
//@Table(name = "applications")
//@Data
//@NoArgsConstructor
//public class Application {
//    
//    public enum ApplicationStatus {
//        PENDING,
//        VIEWED,
//        ACCEPTED,
//        REJECTED
//    }
//
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    private Long id;
//
//    @ManyToOne(fetch = FetchType.EAGER) // EAGER
//    @JoinColumn(name = "project_id", nullable = false)
//    private Project project;
//
//    @ManyToOne(fetch = FetchType.EAGER) // EAGER
//    @JoinColumn(name = "developer_id", nullable = false)
//    private Developer developer;
//
//    
// // --- NAYE FIELDS ---
//    @NotBlank
//    private String contactEmail;
//
//    @NotBlank
//    private String contactPhone;
//    // --- END NAYE FIELDS ---
//    
//    @NotBlank
//    @Column(columnDefinition = "TEXT")
//    private String developerInfoMessage; // Developer ka message
//
//    private String applicationResumePath; // Resume ka path
//
//    @Enumerated(EnumType.STRING)
//    private ApplicationStatus status;
//
//    private Instant appliedAt;
//
//    @PrePersist
//    protected void onApply() {
//        appliedAt = Instant.now();
//        status = ApplicationStatus.PENDING;
//    }
//}

package com.project.marketplace.entity;

import jakarta.persistence.*;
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
        REJECTED,
        COMPLETED // Status for completed projects
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "developer_id", nullable = false)
    private Developer developer;

    // Contact Details provided during application
    private String contactEmail;
    private String contactPhone;

    @Column(columnDefinition = "TEXT")
    private String developerInfoMessage; // Cover letter / Message

    private String applicationResumePath; // Resume file path

    @Enumerated(EnumType.STRING)
    private ApplicationStatus status;

    private Instant appliedAt;

    // --- NEW FIELDS FOR PROOF & CERTIFICATION ---
    
    // 1. Proofs submitted by Developer upon completion
    private String githubLink;
    private String liveDemoLink;
    
    // Note: If you want a separate screenshot file, add: private String proofScreenshotPath;
    // For now, we might reuse resume path logic or just stick to links.

    // 2. Verification Flags
    private boolean isProjectCompletedByOrg; // Step 1: Org marks as complete
    private boolean isAdminVerified;         // Step 2: Admin verifies proofs for certificate
    
    // 3. Timestamps
    private Instant completedAt;             // Time when Org marked as complete
    private Instant certificateGeneratedAt;  // Time when Admin verified/generated certificate

    // ------------------------------------

    @PrePersist
    protected void onApply() {
        appliedAt = Instant.now();
        status = ApplicationStatus.PENDING;
        isProjectCompletedByOrg = false;
        isAdminVerified = false;
    }
    
    // Explicit getters/setters are handled by @Data (Lombok), 
    // but you can add helper methods if needed.

    public boolean isProjectCompletedByOrg() {
        return isProjectCompletedByOrg;
    }

    public void setProjectCompletedByOrg(boolean projectCompletedByOrg) {
        isProjectCompletedByOrg = projectCompletedByOrg;
    }

    public boolean isAdminVerified() {
        return isAdminVerified;
    }

    public void setAdminVerified(boolean adminVerified) {
        isAdminVerified = adminVerified;
    }
}