package com.project.marketplace.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashSet;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnore; // Ignore sensitive data

@Entity
@Table(name = "developers")
@Data
@NoArgsConstructor
public class Developer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String fullName;

    @NotBlank
    private String skills; // Example: "Java, React, MySQL"
    
    private String description;
    private String portfolioUrl;
    private String githubUrl;
    private String linkedinUrl;
    private String experienceLevel;
    
 // --- NEW: ACADEMIC INFORMATION ---
    private String academicCollege;
    private String academicRollNo;
    private String academicBranch;
    private String academicCourse; // e.g. B.Tech, MCA
    private String academicYear;   // e.g. 3rd Year
    // ---------------------------------

//    / --- NEW: PLACEMENT GAMIFICATION ---
    private int placementScore = 0; // Total score from solving questions

    // Track IDs of daily questions this developer has solved to prevent duplicate points
    @ElementCollection
    private Set<Long> solvedQuestionIds = new HashSet<>();
    // -------------------------------

    
    @OneToOne
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    @JsonIgnore // User object ko response mein bhejne se rokta hai
    private User user;
    
   
    

    public Developer(String fullName, String skills, User user) {
        this.fullName = fullName;
        this.skills = skills;
        this.user = user;
    }
    
    



}