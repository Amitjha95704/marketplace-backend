package com.project.marketplace.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Entity
@Table(name = "project_resources")
@Data
@NoArgsConstructor
public class ProjectResource {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "project_id", nullable = false)
    @JsonIgnoreProperties({"organization", "applications"}) // Infinite recursion rokne ke liye
    private Project project;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "uploaded_by", nullable = false)
    private User uploadedBy; // Kisne add kiya (Org ya Dev)

    @Enumerated(EnumType.STRING)
    private ResourceType type;

    private String title;

    @Column(columnDefinition = "TEXT")
    private String content; // URL for links, Filename for files, Text for notes

    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public ProjectResource(Project project, User uploadedBy, ResourceType type, String title, String content) {
        this.project = project;
        this.uploadedBy = uploadedBy;
        this.type = type;
        this.title = title;
        this.content = content;
    }
}