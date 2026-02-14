package com.project.marketplace.controller;

import com.project.marketplace.entity.*;
import com.project.marketplace.repository.*;
import com.project.marketplace.security.services.UserDetailsImpl;
import com.project.marketplace.service.FileStorageService;
import com.project.marketplace.dto.response.MessageResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/workspace")
public class WorkspaceController {

    @Autowired
    private ProjectRepository projectRepository;
    @Autowired
    private ProjectResourceRepository resourceRepository;
    @Autowired
    private ApplicationRepository applicationRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private FileStorageService fileStorageService;

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        return userRepository.findById(userDetails.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    // --- SECURITY CHECK ---
    // Check karein ki user is project ka owner hai YA accepted developer hai
    private boolean hasAccess(Project project, User user) {
        // 1. Agar Org owner hai
        if (project.getOrganization().getUser().getId().equals(user.getId())) {
            return true;
        }
        // 2. Agar Admin hai
        if (user.getRole() == ERole.ROLE_ADMIN) {
            return true;
        }
        // 3. Agar Developer hai aur Accepted application hai
        if (user.getRole() == ERole.ROLE_DEVELOPER) {
             // Developer entity dhoondhein user id se
             // (Simplest way: check application table directly using userId logic via Developer repo link, 
             // but here we will check applications of this project)
             List<Application> apps = applicationRepository.findByProjectId(project.getId());
             for (Application app : apps) {
                 if (app.getDeveloper().getUser().getId().equals(user.getId()) 
                         && app.getStatus() == Application.ApplicationStatus.ACCEPTED) {
                     return true;
                 }
             }
        }
        return false;
    }

    // --- GET ALL RESOURCES ---
    @GetMapping("/{projectId}")
    public ResponseEntity<?> getWorkspaceResources(@PathVariable Long projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found"));
        
        if (!hasAccess(project, getCurrentUser())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new MessageResponse("Access Denied: You are not a member of this project."));
        }

        List<ProjectResource> resources = resourceRepository.findByProjectIdOrderByCreatedAtDesc(projectId);
        return ResponseEntity.ok(resources);
    }

    // --- ADD LINK / NOTE ---
    @PostMapping("/{projectId}/add")
    public ResponseEntity<?> addResource(
            @PathVariable Long projectId,
            @RequestParam("type") String typeStr,
            @RequestParam("title") String title,
            @RequestParam("content") String content) {
        
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found"));
        User user = getCurrentUser();

        if (!hasAccess(project, user)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new MessageResponse("Access Denied"));
        }

        ResourceType type = ResourceType.valueOf(typeStr.toUpperCase());
        ProjectResource resource = new ProjectResource(project, user, type, title, content);
        resourceRepository.save(resource);

        return ResponseEntity.ok(resource);
    }

    // --- ADD FILE ---
    @PostMapping("/{projectId}/upload")
    public ResponseEntity<?> uploadResource(
            @PathVariable Long projectId,
            @RequestParam("title") String title,
            @RequestParam("file") MultipartFile file) {
        
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found"));
        User user = getCurrentUser();

        if (!hasAccess(project, user)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new MessageResponse("Access Denied"));
        }

        String fileName = fileStorageService.storeFile(file);
        ProjectResource resource = new ProjectResource(project, user, ResourceType.FILE, title, fileName);
        resourceRepository.save(resource);

        return ResponseEntity.ok(resource);
    }

    // --- DELETE RESOURCE ---
    @DeleteMapping("/{resourceId}")
    public ResponseEntity<?> deleteResource(@PathVariable Long resourceId) {
        ProjectResource resource = resourceRepository.findById(resourceId)
                .orElseThrow(() -> new RuntimeException("Resource not found"));
        
        User user = getCurrentUser();
        
        // Sirf uploader ya Project Owner delete kar sakta hai
        boolean isOwner = resource.getProject().getOrganization().getUser().getId().equals(user.getId());
        boolean isUploader = resource.getUploadedBy().getId().equals(user.getId());

        if (!isOwner && !isUploader) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new MessageResponse("You can only delete your own resources."));
        }

        resourceRepository.delete(resource);
        return ResponseEntity.ok(new MessageResponse("Resource deleted successfully."));
    }
}