package com.project.marketplace.controller;

import com.project.marketplace.entity.*;
import com.project.marketplace.dto.request.DeveloperProfileUpdateDto; // <-- NAYA IMPORT
import com.project.marketplace.dto.response.RecommendedProjectDto; 
import com.project.marketplace.repository.*;
import com.project.marketplace.security.services.UserDetailsImpl;
import com.project.marketplace.service.EmailService; 
import com.project.marketplace.service.FileStorageService;
import com.project.marketplace.service.GeminiAIService; 
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.project.marketplace.dto.response.MessageResponse;

import jakarta.validation.Valid; // <-- NAYA IMPORT
import java.util.List; 

@RestController
@RequestMapping("/api/dev")
public class DeveloperController {

    @Autowired
    private DeveloperRepository developerRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private EmailService emailService;

    @Autowired
    private GeminiAIService geminiAIService;

    /**
     * Helper method to get the currently authenticated Developer
     */
    private Developer getCurrentDev() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        Long userId = userDetails.getId();
        
        return developerRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Developer profile not found for user"));
    }

    /**
     * POST /api/dev/project/{projectId}/apply
     * Applies to a project with a message and resume.
     * Also sends an email notification to the organization.
     */
    @PostMapping("/project/{projectId}/apply")
    public ResponseEntity<?> applyToProject(
            @PathVariable Long projectId,
            @RequestParam("email") String email,
            @RequestParam("phone") String phone,
            @RequestParam("message") String message,
            @RequestParam("resume") MultipartFile resumeFile) {

        Developer currentDev = getCurrentDev();

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found"));

        // 1. Resume store karein
        String resumeFileName = fileStorageService.storeFile(resumeFile);

        // 2. Application save karein
        Application newApplication = new Application();
        newApplication.setProject(project);
        newApplication.setDeveloper(currentDev);
        newApplication.setContactEmail(email); 
        newApplication.setContactPhone(phone); 
        newApplication.setDeveloperInfoMessage(message);
        newApplication.setApplicationResumePath(resumeFileName);
        
        applicationRepository.save(newApplication);

        // 3. Organization ko DB notification bhejein
        User orgUserToNotify = project.getOrganization().getUser();
        String notificationMessage = "Developer '" + currentDev.getFullName() + "' applied to your project '" + project.getTitle() + "'.";
        
        Notification notification = new Notification(orgUserToNotify, notificationMessage);
        notificationRepository.save(notification);

        // 4. Organization ko EMAIL Bhejein
        try {
            String orgEmail = project.getOrganization().getUser().getEmail();
            String subject = "New Application for Your Project: " + project.getTitle();
            String text = "Hi " + project.getOrganization().getCompanyName() + ",\n\n"
                        + "A new developer, " + currentDev.getFullName() + ", has applied to your project '" + project.getTitle() + "'.\n\n"
                        + "You can view their application details in your dashboard.\n\n"
                        + "Developer's Contact Details:\n"
                        + "Email: " + email + "\n"
                        + "Phone: " + phone + "\n\n"
                        + "Message:\n" + message;
            
            emailService.sendSimpleMessage(orgEmail, subject, text);
        } catch (Exception e) {
            System.err.println("Failed to send application email: " + e.getMessage());
        }

        return ResponseEntity.ok(new MessageResponse("Applied to project successfully!"));
    }

    /**
     * GET /api/dev/my-applications
     * Gets all applications submitted by the currently authenticated developer.
     */
    @GetMapping("/my-applications")
    public ResponseEntity<List<Application>> getMyApplications() {
        Developer currentDev = getCurrentDev();
        List<Application> applications = applicationRepository.findByDeveloperId(currentDev.getId());
        return ResponseEntity.ok(applications);
    }

    /**
     * GET /api/dev/recommendations
     * Gets AI-powered project recommendations for the current developer.
     */
    @GetMapping("/recommendations")
    public ResponseEntity<List<RecommendedProjectDto>> getRecommendedProjects() {
        Developer currentDev = getCurrentDev();
        List<Project> allProjects = projectRepository.findAll();

        // Gemini service ko call karein
        List<RecommendedProjectDto> recommendations = geminiAIService.getRecommendedProjects(currentDev, allProjects);

        return ResponseEntity.ok(recommendations);
    }

    // --- NAYE METHODS "EDIT PROFILE" FEATURE KE LIYE ---

    /**
     * GET /api/dev/profile
     * Gets the current developer's profile data for the "Edit Profile" form.
     */
    @GetMapping("/profile")
    public ResponseEntity<Developer> getDeveloperProfile() {
        Developer currentDev = getCurrentDev();
        return ResponseEntity.ok(currentDev);
    }

    /**
     * PUT /api/dev/profile
     * Updates the current developer's profile.
     */
    @PutMapping("/profile")
    public ResponseEntity<?> updateDeveloperProfile(@Valid @RequestBody DeveloperProfileUpdateDto profileUpdateDto) {
        Developer currentDev = getCurrentDev();
        
        // Data update karein
        currentDev.setFullName(profileUpdateDto.getFullName());
        currentDev.setSkills(profileUpdateDto.getSkills());
        
        // Save karein
        developerRepository.save(currentDev);
        
        return ResponseEntity.ok(new MessageResponse("Profile updated successfully!"));
    }
}

