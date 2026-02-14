//package com.project.marketplace.controller;
//
//import com.project.marketplace.entity.*;
//import com.project.marketplace.dto.request.InviteRequest;
//import com.project.marketplace.dto.request.OrgProfileUpdateDto; // <-- NAYA IMPORT
//import com.project.marketplace.dto.request.UpdateStatusRequest;
//import com.project.marketplace.dto.response.MessageResponse;
//import com.project.marketplace.dto.response.PostProjectResponse;
//import com.project.marketplace.repository.*;
//import com.project.marketplace.security.services.UserDetailsImpl;
//import com.project.marketplace.service.EmailService;
//import com.project.marketplace.service.GeminiAIService;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.security.core.Authentication;
//import org.springframework.security.core.context.SecurityContextHolder;
//import org.springframework.web.bind.annotation.*;
//import org.springframework.transaction.annotation.Transactional;
//import jakarta.validation.Valid;
//
//import java.util.List;
//
//@RestController
//@RequestMapping("/api/org")
//public class OrgController {
//
//    @Autowired
//    private ProjectRepository projectRepository;
//
//    @Autowired
//    private OrganizationRepository organizationRepository;
//
//    @Autowired
//    private ApplicationRepository applicationRepository;
//
//    @Autowired
//    private NotificationRepository notificationRepository;
//
//    @Autowired
//    private EmailService emailService;
//
//    @Autowired
//    private DeveloperRepository developerRepository; 
//
//    @Autowired
//    private GeminiAIService geminiAIService;
//
//    /**
//     * Helper method to get the currently authenticated Organization
//     */
//    private Organization getCurrentOrg() {
//        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
//        Long userId = userDetails.getId();
//        
//        return organizationRepository.findByUserId(userId)
//                .orElseThrow(() -> new RuntimeException("Organization profile not found for user"));
//    }
//
//    /**
//     * POST /api/org/project/post
//     * Creates a new project and suggests matching developers using Gemini AI.
//     */
//    @PostMapping("/project/post")
//    public ResponseEntity<PostProjectResponse> postProject(@Valid @RequestBody Project projectRequest) {
//        Organization currentOrg = getCurrentOrg();
//        
//        // 1. Project Save Karein
//        Project newProject = new Project();
//        newProject.setOrganization(currentOrg);
//        newProject.setTitle(projectRequest.getTitle());
//        newProject.setDescription(projectRequest.getDescription());
//        newProject.setRequiredTools(projectRequest.getRequiredTools());
//        Project savedProject = projectRepository.save(newProject);
//
//        // 2. Saare Developers Fetch Karein
//        List<Developer> allDevelopers = developerRepository.findAll();
//
//        // 3. Gemini se Matches Poochein
//        List<Developer> matches = geminiAIService.getMatches(savedProject, allDevelopers);
//
//        // 4. Naya Response (Project + Suggestions) Bhejein
//        PostProjectResponse response = new PostProjectResponse(savedProject, matches);
//        
//        return ResponseEntity.ok(response);
//    }
//
//    /**
//     * GET /api/org/projects/my
//     * Gets all projects posted by the currently authenticated organization.
//     */
//    @GetMapping("/projects/my")
//    public ResponseEntity<List<Project>> getMyProjects() {
//        Organization currentOrg = getCurrentOrg();
//        List<Project> projects = projectRepository.findByOrganizationId(currentOrg.getId());
//        return ResponseEntity.ok(projects);
//    }
//
//    /**
//     * GET /api/org/project/{projectId}/applications
//     * Gets all applications for a specific project.
//     * Ensures the project belongs to the authenticated organization.
//     */
//    @GetMapping("/project/{projectId}/applications")
//    public ResponseEntity<List<Application>> getApplicationsForProject(@PathVariable Long projectId) {
//        Organization currentOrg = getCurrentOrg();
//        // Check karein ki yeh project isi organization ka hai
//        Project project = projectRepository.findById(projectId)
//                .orElseThrow(() -> new RuntimeException("Project not found"));
//        
//        if (!project.getOrganization().getId().equals(currentOrg.getId())) {
//             return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
//        }
//
//        List<Application> applications = applicationRepository.findByProjectId(projectId);
//        return ResponseEntity.ok(applications);
//    }
//
//    /**
//     * POST /api/org/application/{appId}/update-status
//     * Updates an application's status (e.g., ACCEPTED, REJECTED)
//     * and sends a notification email to the developer.
//     */
//    @PostMapping("/application/{appId}/update-status")
//    public ResponseEntity<?> updateApplicationStatus(
//            @PathVariable Long appId,
//            @Valid @RequestBody UpdateStatusRequest statusRequest) {
//        
//        Organization currentOrg = getCurrentOrg();
//
//        // Application ko fetch karein
//        Application application = applicationRepository.findById(appId)
//                .orElseThrow(() -> new RuntimeException("Application not found"));
//
//        Project project = application.getProject();
//
//        // Check ownership (security check)
//        if (!project.getOrganization().getId().equals(currentOrg.getId())) {
//            return ResponseEntity.status(HttpStatus.FORBIDDEN)
//                    .body(new MessageResponse("Error: This application does not belong to one of your projects."));
//        }
//
//        // Status update karein
//        Application.ApplicationStatus newStatus = statusRequest.getStatus();
//        application.setStatus(newStatus);
//        applicationRepository.save(application);
//
//        // Developer ko DB notification bhejein
//        User devUserToNotify = application.getDeveloper().getUser();
//        String notificationMessage = "Your application for project '" + project.getTitle() + "' has been " + newStatus.toString() + ".";
//        
//        Notification notification = new Notification(devUserToNotify, notificationMessage);
//        notificationRepository.save(notification);
//
//        // Developer ko EMAIL Bhejein
//         try {
//            String devEmail = application.getDeveloper().getUser().getEmail();
//            String subject = "Application Status Updated for: ".concat(project.getTitle());
//            String text = "Hi " + application.getDeveloper().getFullName() + ",\n\n"
//                        + "Good news! Your application for the project '" + project.getTitle() + "' "
//                        + "has been " + newStatus.toString().toLowerCase() + " by " + currentOrg.getCompanyName() + ".\n\n"
//                        + "You can check your dashboard for more details.";
//            
//            emailService.sendSimpleMessage(devEmail, subject, text);
//        } catch (Exception e) {
//            System.err.println("Failed to send status update email: " + e.getMessage());
//        }
//
//        return ResponseEntity.ok(new MessageResponse("Application status updated to " + newStatus));
//    }
//
//    /**
//     * DELETE /api/org/project/{projectId}
//     * Deletes a project.
//     * This will also delete all applications associated with this project.
//     */
//    @DeleteMapping("/project/{projectId}")
//    @Transactional // Ensures this operation is all-or-nothing (atomic)
//    public ResponseEntity<?> deleteProject(@PathVariable Long projectId) {
//        Organization currentOrg = getCurrentOrg();
//
//        // 1. Project ko fetch karein
//        Project project = projectRepository.findById(projectId)
//                .orElseThrow(() -> new RuntimeException("Project not found"));
//
//        // 2. Security Check: Check karein ki yeh project isi organization ka hai
//        if (!project.getOrganization().getId().equals(currentOrg.getId())) {
//            return ResponseEntity.status(HttpStatus.FORBIDDEN)
//                    .body(new MessageResponse("Error: You are not authorized to delete this project."));
//        }
//
//        // 3. Saari related applications ko delete karein
//        List<Application> applications = applicationRepository.findByProjectId(projectId);
//        applicationRepository.deleteAll(applications);
//        
//        // 4. Ab project ko delete karein
//        projectRepository.delete(project);
//
//        return ResponseEntity.ok(new MessageResponse("Project and all its applications deleted successfully."));
//    }
//
//    /**
//     * POST /api/org/invite/{developerId}
//     * Invites a developer (suggested by AI) to a specific project.
//     */
//    @PostMapping("/invite/{developerId}")
//    public ResponseEntity<?> inviteDeveloper(
//            @PathVariable Long developerId,
//            @Valid @RequestBody InviteRequest inviteRequest) {
//        
//        Organization currentOrg = getCurrentOrg();
//
//        // 1. Developer ko fetch karein
//        Developer developer = developerRepository.findById(developerId)
//                .orElseThrow(() -> new RuntimeException("Developer not found"));
//
//        // 2. Project ko fetch karein (using projectId from request body)
//        Project project = projectRepository.findById(inviteRequest.getProjectId())
//                .orElseThrow(() -> new RuntimeException("Project not found"));
//
//        // 3. Security Check: Kya yeh project isi organization ka hai?
//        if (!project.getOrganization().getId().equals(currentOrg.getId())) {
//            return ResponseEntity.status(HttpStatus.FORBIDDEN)
//                    .body(new MessageResponse("Error: This project does not belong to your organization."));
//        }
//
//        // 4. Developer ko email bhejein
//        try {
//            String devEmail = developer.getUser().getEmail();
//            String subject = "You're Invited! Project Opportunity: " + project.getTitle();
//            String text = "Hi " + developer.getFullName() + ",\n\n"
//                        + "The organization '" + currentOrg.getCompanyName() + "' has invited you to apply for their project: '" + project.getTitle() + "'.\n\n"
//                        + "They found your profile through our AI matching system and think your skills (" + developer.getSkills() + ") would be a great fit.\n\n"
//                        + "Please log in to your dashboard to view the project details and apply.\n\n"
//                        + "Best regards,\nThe ProjectHub Team";
//            
//            emailService.sendSimpleMessage(devEmail, subject, text);
//        } catch (Exception e) {
//            System.err.println("Failed to send invitation email: " + e.getMessage());
//            return ResponseEntity.internalServerError().body(new MessageResponse("Failed to send email."));
//        }
//
//        // 5. Developer ko DB notification bhi bhejein (Optional, but good)
//        Notification notification = new Notification(
//            developer.getUser(), 
//            currentOrg.getCompanyName() + " invited you to their project: " + project.getTitle()
//        );
//        notificationRepository.save(notification);
//
//        return ResponseEntity.ok(new MessageResponse("Invitation sent successfully to " + developer.getFullName()));
//    }
//
//    // --- NAYE METHODS "EDIT PROFILE" FEATURE KE LIYE ---
//
//    /**
//     * GET /api/org/profile
//     * Gets the current organization's profile data for the "Edit Profile" form.
//     */
//    @GetMapping("/profile")
//    public ResponseEntity<Organization> getOrganizationProfile() {
//        Organization currentOrg = getCurrentOrg();
//        return ResponseEntity.ok(currentOrg);
//    }
//
//    /**
//     * PUT /api/org/profile
//     * Updates the current organization's profile.
//     */
//    @PutMapping("/profile")
//    public ResponseEntity<?> updateOrganizationProfile(@Valid @RequestBody OrgProfileUpdateDto profileUpdateDto) {
//        Organization currentOrg = getCurrentOrg();
//
//        // Data update karein
//        currentOrg.setCompanyName(profileUpdateDto.getCompanyName());
//        currentOrg.setWebsite(profileUpdateDto.getWebsite());
//        
//        // Save karein
//        organizationRepository.save(currentOrg);
//
//        return ResponseEntity.ok(new MessageResponse("Profile updated successfully!"));
//    }
//}
//

package com.project.marketplace.controller;

import com.project.marketplace.entity.*;
import com.project.marketplace.dto.request.InviteRequest;
import com.project.marketplace.dto.request.OrgProfileUpdateDto;
import com.project.marketplace.dto.request.UpdateStatusRequest;
import com.project.marketplace.dto.response.MessageResponse;
import com.project.marketplace.dto.response.PostProjectResponse;
import com.project.marketplace.repository.*;
import com.project.marketplace.security.services.UserDetailsImpl;
import com.project.marketplace.service.EmailService;
import com.project.marketplace.service.GeminiAIService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;
import jakarta.validation.Valid;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/org")
public class OrgController {

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private OrganizationRepository organizationRepository;

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private DeveloperRepository developerRepository; 

    @Autowired
    private GeminiAIService geminiAIService;

    /**
     * Helper method to get the currently authenticated Organization
     */
    private Organization getCurrentOrg() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        Long userId = userDetails.getId();
        
        return organizationRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Organization profile not found for user"));
    }

    /**
     * POST /api/org/project/post
     * Creates a new project and suggests matching developers using Gemini AI.
     */
    @PostMapping("/project/post")
    public ResponseEntity<PostProjectResponse> postProject(@Valid @RequestBody Project projectRequest) {
        Organization currentOrg = getCurrentOrg();
        
        // 1. Project Save Karein
        Project newProject = new Project();
        newProject.setOrganization(currentOrg);
        newProject.setTitle(projectRequest.getTitle());
        newProject.setDescription(projectRequest.getDescription());
        newProject.setRequiredTools(projectRequest.getRequiredTools());
        Project savedProject = projectRepository.save(newProject);

        // 2. Saare Developers Fetch Karein
        List<Developer> allDevelopers = developerRepository.findAll();

        // 3. Gemini se Matches Poochein
        List<Developer> matches = geminiAIService.getMatches(savedProject, allDevelopers);

        // 4. Naya Response (Project + Suggestions) Bhejein
        PostProjectResponse response = new PostProjectResponse(savedProject, matches);
        
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/org/projects/my
     * Gets all projects posted by the currently authenticated organization.
     */
    @GetMapping("/projects/my")
    public ResponseEntity<List<Project>> getMyProjects() {
        Organization currentOrg = getCurrentOrg();
        List<Project> projects = projectRepository.findByOrganizationId(currentOrg.getId());
        return ResponseEntity.ok(projects);
    }

    /**
     * GET /api/org/project/{projectId}/applications
     * Gets all applications for a specific project.
     * Ensures the project belongs to the authenticated organization.
     */
    @GetMapping("/project/{projectId}/applications")
    public ResponseEntity<List<Application>> getApplicationsForProject(@PathVariable Long projectId) {
        Organization currentOrg = getCurrentOrg();
        // Check karein ki yeh project isi organization ka hai
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found"));
        
        if (!project.getOrganization().getId().equals(currentOrg.getId())) {
             return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        List<Application> applications = applicationRepository.findByProjectId(projectId);
        return ResponseEntity.ok(applications);
    }

    /**
     * POST /api/org/application/{appId}/update-status
     * Updates an application's status (e.g., ACCEPTED, REJECTED)
     * and sends a notification email to the developer.
     */
    @PostMapping("/application/{appId}/update-status")
    public ResponseEntity<?> updateApplicationStatus(
            @PathVariable Long appId,
            @Valid @RequestBody UpdateStatusRequest statusRequest) {
        
        Organization currentOrg = getCurrentOrg();

        // Application ko fetch karein
        Application application = applicationRepository.findById(appId)
                .orElseThrow(() -> new RuntimeException("Application not found"));

        Project project = application.getProject();

        // Check ownership (security check)
        if (!project.getOrganization().getId().equals(currentOrg.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new MessageResponse("Error: This application does not belong to one of your projects."));
        }

        // Status update karein
        Application.ApplicationStatus newStatus = statusRequest.getStatus();
        application.setStatus(newStatus);
        applicationRepository.save(application);

        // Developer ko DB notification bhejein
        User devUserToNotify = application.getDeveloper().getUser();
        String notificationMessage = "Your application for project '" + project.getTitle() + "' has been " + newStatus.toString() + ".";
        
        Notification notification = new Notification(devUserToNotify, notificationMessage);
        notificationRepository.save(notification);

        // Developer ko EMAIL Bhejein
         try {
            String devEmail = application.getDeveloper().getUser().getEmail();
            String subject = "Application Status Updated for: ".concat(project.getTitle());
            String text = "Hi ".concat(application.getDeveloper().getFullName()).concat(",\n\n")
                        + "Good news! Your application for the project '".concat(project.getTitle()).concat("' ")
                        + "has been ".concat(newStatus.toString().toLowerCase()).concat(" by ").concat(currentOrg.getCompanyName()).concat(".\n\n")
                        + "You can check your dashboard for more details.";
            
            emailService.sendSimpleMessage(devEmail, subject, text);
        } catch (Exception e) {
            System.err.println("Failed to send status update email: " + e.getMessage());
        }

        return ResponseEntity.ok(new MessageResponse("Application status updated to " + newStatus));
    }

    /**
     * POST /api/org/application/{appId}/complete
     * Marks the project as completed by the organization.
     * This is step 1 for generating the final certificate.
     */
    @PostMapping("/application/{appId}/complete")
    public ResponseEntity<?> markProjectCompleted(@PathVariable Long appId) {
        Organization currentOrg = getCurrentOrg();
        
        Application application = applicationRepository.findById(appId)
                .orElseThrow(() -> new RuntimeException("Application not found"));

        // Security Check
        if (!application.getProject().getOrganization().getId().equals(currentOrg.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new MessageResponse("Unauthorized"));
        }

        // Update Status
        application.setProjectCompletedByOrg(true);
        application.setCompletedAt(Instant.now());
        
        applicationRepository.save(application);

        // Notify Developer (Email) - Optional but good UX
        try {
             String devEmail = application.getDeveloper().getUser().getEmail();
             emailService.sendSimpleMessage(devEmail, 
                 "Project Marked as Completed", 
                 "Great job! The organization has marked your project '" + application.getProject().getTitle() + "' as completed. It is now pending final admin verification for your certificate.");
        } catch (Exception e) {
            System.err.println("Failed to send completion email: " + e.getMessage());
        }

        return ResponseEntity.ok(new MessageResponse("Project marked as completed. Sent to Admin for verification."));
    }

    /**
     * DELETE /api/org/project/{projectId}
     * Deletes a project.
     * This will also delete all applications associated with this project.
     */
    @DeleteMapping("/project/{projectId}")
    @Transactional // Ensures this operation is all-or-nothing (atomic)
    public ResponseEntity<?> deleteProject(@PathVariable Long projectId) {
        Organization currentOrg = getCurrentOrg();

        // 1. Project ko fetch karein
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found"));

        // 2. Security Check: Check karein ki yeh project isi organization ka hai
        if (!project.getOrganization().getId().equals(currentOrg.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new MessageResponse("Error: You are not authorized to delete this project."));
        }

        // 3. Saari related applications ko delete karein
        List<Application> applications = applicationRepository.findByProjectId(projectId);
        applicationRepository.deleteAll(applications);
        
        // 4. Ab project ko delete karein
        projectRepository.delete(project);

        return ResponseEntity.ok(new MessageResponse("Project and all its applications deleted successfully."));
    }

    /**
     * POST /api/org/invite/{developerId}
     * Invites a developer (suggested by AI) to a specific project.
     */
    @PostMapping("/invite/{developerId}")
    public ResponseEntity<?> inviteDeveloper(
            @PathVariable Long developerId,
            @Valid @RequestBody InviteRequest inviteRequest) {
        
        Organization currentOrg = getCurrentOrg();

        // 1. Developer ko fetch karein
        Developer developer = developerRepository.findById(developerId)
                .orElseThrow(() -> new RuntimeException("Developer not found"));

        // 2. Project ko fetch karein (using projectId from request body)
        Project project = projectRepository.findById(inviteRequest.getProjectId())
                .orElseThrow(() -> new RuntimeException("Project not found"));

        // 3. Security Check: Kya yeh project isi organization ka hai?
        if (!project.getOrganization().getId().equals(currentOrg.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new MessageResponse("Error: This project does not belong to your organization."));
        }

        // 4. Developer ko email bhejein
        try {
            String devEmail = developer.getUser().getEmail();
            String subject = "Project Invitation: You've been invited to apply!";
            String text = "Hi " + developer.getFullName() + ",\n\n"
                        + "The organization '" + currentOrg.getCompanyName() + "' has invited you to apply for their project: '" + project.getTitle() + "'.\n\n"
                        + "They found your profile through our AI matching system and think your skills (" + developer.getSkills() + ") would be a great fit.\n\n"
                        + "Please log in to your dashboard to view the project details and apply.\n\n"
                        + "Best regards,\nThe ProjectHub Team";
            
            emailService.sendSimpleMessage(devEmail, subject, text);
        } catch (Exception e) {
            System.err.println("Failed to send invitation email: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new MessageResponse("Error: Could not send email."));
        }

        // 5. Developer ko DB notification bhi bhejein (Optional, but good)
        Notification notification = new Notification(
            developer.getUser(), 
            currentOrg.getCompanyName() + " invited you to their project: " + project.getTitle()
        );
        notificationRepository.save(notification);

        return ResponseEntity.ok(new MessageResponse("Invitation sent successfully to " + developer.getFullName()));
    }

    // --- EDIT PROFILE ---

    /**
     * GET /api/org/profile
     * Gets the current organization's profile data for the "Edit Profile" form.
     */
    @GetMapping("/profile")
    public ResponseEntity<Organization> getOrganizationProfile() {
        Organization currentOrg = getCurrentOrg();
        return ResponseEntity.ok(currentOrg);
    }

    /**
     * PUT /api/org/profile
     * Updates the current organization's profile.
     */
    @PutMapping("/profile")
    public ResponseEntity<?> updateOrganizationProfile(@Valid @RequestBody OrgProfileUpdateDto profileUpdateDto) {
        Organization currentOrg = getCurrentOrg();

        // Data update karein
        currentOrg.setCompanyName(profileUpdateDto.getCompanyName());
        currentOrg.setWebsite(profileUpdateDto.getWebsite());
//        currentOrg.setDescription(profileUpdateDto.getDescription()); // Add description
        
        // Save karein
        organizationRepository.save(currentOrg);

        return ResponseEntity.ok(new MessageResponse("Profile updated successfully!"));
    }
}
