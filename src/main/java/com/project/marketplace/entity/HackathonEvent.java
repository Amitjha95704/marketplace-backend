package com.project.marketplace.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "hackathon_events")
@Data
@NoArgsConstructor
public class HackathonEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;           // e.g. Smart India Hackathon
    private String organizer;      // e.g. Govt of India / Google
    private String description;    // Event details
    private String registrationLink; // External URL
    private LocalDate eventDate;   // When is it happening?

    private LocalDateTime createdAt;
    
    // --- NEW FIELDS: LOCATION ---
    private String state;
    private String city;
    // ----------------------------

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public HackathonEvent(String name, String organizer, String description, String registrationLink, LocalDate eventDate, String state, String city) {
        this.name = name;
        this.organizer = organizer;
        this.description = description;
        this.registrationLink = registrationLink;
        this.eventDate = eventDate;
        this.state = state;
        this.city = city;
    }
}