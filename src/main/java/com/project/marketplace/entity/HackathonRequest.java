//package com.project.marketplace.entity;
//
//import jakarta.persistence.*;
//import jakarta.validation.constraints.NotBlank;
//import lombok.Data;
//import lombok.NoArgsConstructor;
//import java.time.LocalDateTime;
//
//@Entity
//@Table(name = "hackathon_requests")
//@Data
//@NoArgsConstructor
//public class HackathonRequest {
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    private Long id;
//
//    @ManyToOne(fetch = FetchType.EAGER)
//    @JoinColumn(name = "organizer_id", nullable = false)
//    private User organizer; // Developer who posted this
//
//    @NotBlank
//    private String hackathonName;
//
//    @NotBlank
//    private String description; // Idea or Team Goal
//
//    @NotBlank
//    private String lookingFor; // e.g. "Frontend Dev, AI Expert"
//
//    private LocalDateTime createdAt;
//    
//    // Kitne log chahiye (Team Size)
//    private int teamSize;
//
//    // Contact Email (Auto-filled from user but can be custom)
//    private String contactEmail;
//
//    @PrePersist
//    protected void onCreate() {
//        createdAt = LocalDateTime.now();
//    }
//
//    public HackathonRequest(User organizer, String hackathonName, String description, String lookingFor, int teamSize, String contactEmail) {
//        this.organizer = organizer;
//        this.hackathonName = hackathonName;
//        this.description = description;
//        this.lookingFor = lookingFor;
//        this.teamSize = teamSize;
//        this.contactEmail = contactEmail;
//    }
//}

package com.project.marketplace.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Min;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "hackathon_requests")
@Data
@NoArgsConstructor
public class HackathonRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "organizer_id", nullable = false)
    private User organizer; // Developer who posted this

    @NotBlank(message = "Hackathon name is required")
    private String hackathonName;

    @NotBlank(message = "Description is required")
    @Column(columnDefinition = "TEXT")
    private String description; // Idea or Team Goal

    @NotBlank(message = "Roles you are looking for are required")
    private String lookingFor; // e.g. "Frontend Dev, AI Expert"

    private LocalDateTime createdAt;
    
    // Team Size (Number of people needed)
    @Min(value = 1, message = "Team size must be at least 1")
    private int teamSize;

    // Contact Email (Auto-filled from user but can be custom)
    private String contactEmail;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public HackathonRequest(User organizer, String hackathonName, String description, String lookingFor, int teamSize, String contactEmail) {
        this.organizer = organizer;
        this.hackathonName = hackathonName;
        this.description = description;
        this.lookingFor = lookingFor;
        this.teamSize = teamSize;
        this.contactEmail = contactEmail;
    }
}