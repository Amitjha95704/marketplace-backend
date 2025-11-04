package com.project.marketplace.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;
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