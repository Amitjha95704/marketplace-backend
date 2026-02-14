package com.project.marketplace.controller;

import com.project.marketplace.entity.Project;
import com.project.marketplace.repository.ProjectRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Sort; // Sort ke liye import

import java.util.List;

//@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    @Autowired
    private ProjectRepository projectRepository;

    @GetMapping("/all")
    public ResponseEntity<List<Project>> getAllProjects() {
        // Saare projects, naye se purane order mein
        List<Project> projects = projectRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
        return ResponseEntity.ok(projects);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Project> getProjectById(@PathVariable Long id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Project not found"));
        return ResponseEntity.ok(project);
    }
    
    /**
     * GET /api/projects/search?query=abc
     * Searches for projects based on a query string.
     * Checks title, description, and required tools.
     */
    @GetMapping("/search")
    public ResponseEntity<List<Project>> searchProjects(@RequestParam("query") String query) {
        if (query == null || query.trim().isEmpty()) {
            // If search query is empty, return all projects
            return getAllProjects();
        }
        List<Project> projects = projectRepository.searchProjects(query);
        return ResponseEntity.ok(projects);
    }
}