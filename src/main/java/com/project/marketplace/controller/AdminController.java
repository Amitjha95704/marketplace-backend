//
////package com.project.marketplace.controller;
////
////    import com.project.marketplace.entity.*;
////    import com.project.marketplace.repository.*;
////    import com.project.marketplace.dto.response.MessageResponse;
////    import org.springframework.beans.factory.annotation.Autowired;
////    import org.springframework.http.ResponseEntity;
////    import org.springframework.web.bind.annotation.*;
////    import org.springframework.transaction.annotation.Transactional;
////
////    import java.util.HashMap;
////    import java.util.List;
////    import java.util.Map;
////
////    @RestController
////    @RequestMapping("/api/admin")
////    public class AdminController {
////
////        @Autowired
////        private UserRepository userRepository;
////        @Autowired
////        private ProjectRepository projectRepository;
////        @Autowired
////        private DeveloperRepository developerRepository;
////        @Autowired
////        private OrganizationRepository organizationRepository;
////        @Autowired
////        private ApplicationRepository applicationRepository;
////        @Autowired
////        private NotificationRepository notificationRepository; // Ensure this is autowired
////
////        // --- STATS ---
////        @GetMapping("/stats")
////        public ResponseEntity<?> getStats() {
////            Map<String, Long> stats = new HashMap<>();
////            stats.put("totalUsers", userRepository.count());
////            stats.put("totalProjects", projectRepository.count());
////            stats.put("totalApplications", applicationRepository.count());
////            return ResponseEntity.ok(stats);
////        }
////
////        // --- MANAGE USERS ---
////        @GetMapping("/users")
////        public ResponseEntity<List<User>> getAllUsers() {
////            return ResponseEntity.ok(userRepository.findAll());
////        }
////
////        @DeleteMapping("/user/{id}")
////        @Transactional
////        public ResponseEntity<?> deleteUser(@PathVariable Long id) {
////            User user = userRepository.findById(id)
////                    .orElseThrow(() -> new RuntimeException("User not found"));
////
////            // 1. Sabse pehle Notifications delete karein (Fix for Foreign Key Error)
////            notificationRepository.deleteByUserToNotifyId(id);
////
////            // 2. Phir role ke hisaab se baaki data delete karein
////            if (user.getRole() == ERole.ROLE_DEVELOPER) {
////                developerRepository.findByUserId(id).ifPresent(dev -> {
////                    // Delete their applications first
////                    List<Application> apps = applicationRepository.findByDeveloperId(dev.getId());
////                    applicationRepository.deleteAll(apps);
////                    developerRepository.delete(dev);
////                });
////            } else if (user.getRole() == ERole.ROLE_ORGANIZATION) {
////                organizationRepository.findByUserId(id).ifPresent(org -> {
////                    // Delete their projects (and project applications)
////                    List<Project> projects = projectRepository.findByOrganizationId(org.getId());
////                    for (Project p : projects) {
////                        List<Application> apps = applicationRepository.findByProjectId(p.getId());
////                        applicationRepository.deleteAll(apps);
////                        projectRepository.delete(p);
////                    }
////                    organizationRepository.delete(org);
////                });
////            }
////
////            // 3. Aakhiri mein User delete karein
////            userRepository.delete(user);
////            return ResponseEntity.ok(new MessageResponse("User and all related data deleted successfully."));
////        }
////
////        // --- MANAGE PROJECTS ---
////        @GetMapping("/projects")
////        public ResponseEntity<List<Project>> getAllProjects() {
////            return ResponseEntity.ok(projectRepository.findAll());
////        }
////
////        @DeleteMapping("/project/{id}")
////        @Transactional
////        public ResponseEntity<?> deleteProject(@PathVariable Long id) {
////            List<Application> apps = applicationRepository.findByProjectId(id);
////            applicationRepository.deleteAll(apps);
////            projectRepository.deleteById(id);
////            return ResponseEntity.ok(new MessageResponse("Project deleted by Admin."));
////        }
////
////        // --- NEW: MANAGE APPLICATIONS ---
////        @GetMapping("/applications")
////        public ResponseEntity<List<Application>> getAllApplications() {
////            return ResponseEntity.ok(applicationRepository.findAll());
////        }
////
////        @DeleteMapping("/application/{id}")
////        @Transactional
////        public ResponseEntity<?> deleteApplication(@PathVariable Long id) {
////            applicationRepository.deleteById(id);
////            return ResponseEntity.ok(new MessageResponse("Application deleted by Admin."));
////        }
////    }
//
//package com.project.marketplace.controller;
//
//import com.project.marketplace.entity.*;
//import com.project.marketplace.repository.*;
//import com.project.marketplace.dto.response.MessageResponse;
//import com.project.marketplace.service.EmailService; // <-- Import for Certificate notification
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.time.Instant;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//
//@RestController
//@RequestMapping("/api/admin")
//public class AdminController {
//
//    @Autowired
//    private UserRepository userRepository;
//    @Autowired
//    private ProjectRepository projectRepository;
//    @Autowired
//    private DeveloperRepository developerRepository;
//    @Autowired
//    private OrganizationRepository organizationRepository;
//    @Autowired
//    private ApplicationRepository applicationRepository;
//    @Autowired
//    private NotificationRepository notificationRepository; // Required for safe deletion
//    
//    @Autowired
//    private EmailService emailService;
//
//    // --- STATS ---
//    @GetMapping("/stats")
//    public ResponseEntity<?> getStats() {
//        Map<String, Long> stats = new HashMap<>();
//        stats.put("totalUsers", userRepository.count());
//        stats.put("totalProjects", projectRepository.count());
//        stats.put("totalApplications", applicationRepository.count());
//        return ResponseEntity.ok(stats);
//    }
//
//    // --- MANAGE USERS ---
//    @GetMapping("/users")
//    public ResponseEntity<List<User>> getAllUsers() {
//        return ResponseEntity.ok(userRepository.findAll());
//    }
//
//    @DeleteMapping("/user/{id}")
//    @Transactional
//    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
//        User user = userRepository.findById(id)
//                .orElseThrow(() -> new RuntimeException("User not found"));
//
//        // 1. Delete Notifications first (Fix for Foreign Key Error)
//        // Ensure deleteByUserToNotifyId exists in NotificationRepository
//        notificationRepository.deleteByUserToNotifyId(id);
//
//        // 2. Delete associated data based on role
//        if (user.getRole() == ERole.ROLE_DEVELOPER) {
//            developerRepository.findByUserId(id).ifPresent(dev -> {
//                // Delete their applications first
//                List<Application> apps = applicationRepository.findByDeveloperId(dev.getId());
//                applicationRepository.deleteAll(apps);
//                developerRepository.delete(dev);
//            });
//        } else if (user.getRole() == ERole.ROLE_ORGANIZATION) {
//            organizationRepository.findByUserId(id).ifPresent(org -> {
//                // Delete their projects (and project applications)
//                List<Project> projects = projectRepository.findByOrganizationId(org.getId());
//                for (Project p : projects) {
//                    List<Application> apps = applicationRepository.findByProjectId(p.getId());
//                    applicationRepository.deleteAll(apps);
//                    projectRepository.delete(p);
//                }
//                organizationRepository.delete(org);
//            });
//        }
//
//        // 3. Finally delete the user
//        userRepository.delete(user);
//        return ResponseEntity.ok(new MessageResponse("User and all related data deleted successfully."));
//    }
//
//    // --- MANAGE PROJECTS ---
//    @GetMapping("/projects")
//    public ResponseEntity<List<Project>> getAllProjects() {
//        return ResponseEntity.ok(projectRepository.findAll());
//    }
//
//    @DeleteMapping("/project/{id}")
//    @Transactional
//    public ResponseEntity<?> deleteProject(@PathVariable Long id) {
//        List<Application> apps = applicationRepository.findByProjectId(id);
//        applicationRepository.deleteAll(apps);
//        projectRepository.deleteById(id);
//        return ResponseEntity.ok(new MessageResponse("Project deleted by Admin."));
//    }
//
//    // --- MANAGE APPLICATIONS ---
//    @GetMapping("/applications")
//    public ResponseEntity<List<Application>> getAllApplications() {
//        return ResponseEntity.ok(applicationRepository.findAll());
//    }
//
//    @DeleteMapping("/application/{id}")
//    @Transactional
//    public ResponseEntity<?> deleteApplication(@PathVariable Long id) {
//        applicationRepository.deleteById(id);
//        return ResponseEntity.ok(new MessageResponse("Application deleted by Admin."));
//    }
//
//    // --- CERTIFICATE VERIFICATION (New Feature) ---
//    @PostMapping("/application/{appId}/verify-certificate")
//    public ResponseEntity<?> verifyAndGenerateCertificate(@PathVariable Long appId) {
//        Application application = applicationRepository.findById(appId)
//                .orElseThrow(() -> new RuntimeException("Application not found"));
//
//        // Check if Org marked it as complete
//        if (!application.isProjectCompletedByOrg()) {
//            return ResponseEntity.badRequest().body(new MessageResponse("Organization has not marked this project as completed yet."));
//        }
//
//        // Approve Certificate
//        application.setAdminVerified(true);
//        application.setCertificateGeneratedAt(Instant.now());
//        
//        applicationRepository.save(application);
//
//        // Notify Developer
//        try {
//            if(application.getDeveloper().getUser() != null) {
//                String devEmail = application.getDeveloper().getUser().getEmail();
//                emailService.sendSimpleMessage(devEmail, 
//                    "Certificate Generated!", 
//                    "Congratulations! Your project completion certificate has been verified by Admin and is now available on your dashboard.");
//            }
//        } catch (Exception e) {
//             System.err.println("Failed to send certificate email: " + e.getMessage());
//        }
//
//        return ResponseEntity.ok(new MessageResponse("Certificate verified and generated successfully."));
//    }
//}

package com.project.marketplace.controller;

import com.project.marketplace.entity.*;
import com.project.marketplace.repository.*;
import com.project.marketplace.dto.response.MessageResponse;
import com.project.marketplace.service.EmailService; 
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Sort; // Import Sort

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ProjectRepository projectRepository;
    @Autowired
    private DeveloperRepository developerRepository;
    @Autowired
    private OrganizationRepository organizationRepository;
    @Autowired
    private ApplicationRepository applicationRepository;
    @Autowired
    private NotificationRepository notificationRepository;
    @Autowired
    private MockInterviewRepository mockInterviewRepository; // <-- NEW AUTOWIRE
    
    @Autowired
    private EmailService emailService;

    // --- STATS ---
    @GetMapping("/stats")
    public ResponseEntity<?> getStats() {
        Map<String, Long> stats = new HashMap<>();
        stats.put("totalUsers", userRepository.count());
        stats.put("totalProjects", projectRepository.count());
        stats.put("totalApplications", applicationRepository.count());
        stats.put("totalInterviews", mockInterviewRepository.count()); // <-- NEW STAT
        return ResponseEntity.ok(stats);
    }

    // --- MANAGE USERS ---
    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(userRepository.findAll());
    }

    @DeleteMapping("/user/{id}")
    @Transactional
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        notificationRepository.deleteByUserToNotifyId(id);

        if (user.getRole() == ERole.ROLE_DEVELOPER) {
            developerRepository.findByUserId(id).ifPresent(dev -> {
                List<Application> apps = applicationRepository.findByDeveloperId(dev.getId());
                applicationRepository.deleteAll(apps);
                developerRepository.delete(dev);
            });
        } else if (user.getRole() == ERole.ROLE_ORGANIZATION) {
            organizationRepository.findByUserId(id).ifPresent(org -> {
                List<Project> projects = projectRepository.findByOrganizationId(org.getId());
                for (Project p : projects) {
                    List<Application> apps = applicationRepository.findByProjectId(p.getId());
                    applicationRepository.deleteAll(apps);
                    projectRepository.delete(p);
                }
                organizationRepository.delete(org);
            });
        }

        userRepository.delete(user);
        return ResponseEntity.ok(new MessageResponse("User and all related data deleted successfully."));
    }

    // --- MANAGE PROJECTS ---
    @GetMapping("/projects")
    public ResponseEntity<List<Project>> getAllProjects() {
        return ResponseEntity.ok(projectRepository.findAll());
    }

    @DeleteMapping("/project/{id}")
    @Transactional
    public ResponseEntity<?> deleteProject(@PathVariable Long id) {
        List<Application> apps = applicationRepository.findByProjectId(id);
        applicationRepository.deleteAll(apps);
        projectRepository.deleteById(id);
        return ResponseEntity.ok(new MessageResponse("Project deleted by Admin."));
    }

    // --- MANAGE APPLICATIONS ---
    @GetMapping("/applications")
    public ResponseEntity<List<Application>> getAllApplications() {
        return ResponseEntity.ok(applicationRepository.findAll());
    }

    @DeleteMapping("/application/{id}")
    @Transactional
    public ResponseEntity<?> deleteApplication(@PathVariable Long id) {
        applicationRepository.deleteById(id);
        return ResponseEntity.ok(new MessageResponse("Application deleted by Admin."));
    }

    // --- CERTIFICATE VERIFICATION ---
    @PostMapping("/application/{appId}/verify-certificate")
    public ResponseEntity<?> verifyAndGenerateCertificate(@PathVariable Long appId) {
        Application application = applicationRepository.findById(appId)
                .orElseThrow(() -> new RuntimeException("Application not found"));

        if (!application.isProjectCompletedByOrg()) {
            return ResponseEntity.badRequest().body(new MessageResponse("Organization has not marked this project as completed yet."));
        }

        application.setAdminVerified(true);
        application.setCertificateGeneratedAt(Instant.now());
        applicationRepository.save(application);

        try {
            if(application.getDeveloper().getUser() != null) {
                String devEmail = application.getDeveloper().getUser().getEmail();
                emailService.sendSimpleMessage(devEmail, 
                    "Certificate Generated!", 
                    "Congratulations! Your project completion certificate has been verified by Admin and is now available on your dashboard.");
            }
        } catch (Exception e) {
             System.err.println("Failed to send certificate email: " + e.getMessage());
        }

        return ResponseEntity.ok(new MessageResponse("Certificate verified and generated successfully."));
    }

    // --- NEW: INTERVIEW INSIGHTS ---
    @GetMapping("/interviews")
    public ResponseEntity<List<Map<String, Object>>> getAllInterviews() {
        List<MockInterview> interviews = mockInterviewRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
        
        // Convert to simplified map to avoid sending huge chat history if not needed, 
        // OR send full object if you want to show report popup.
        // Let's send full object but maybe trim history for list view? 
        // Ideally we send everything and frontend handles display.
        
        List<Map<String, Object>> result = interviews.stream().map(interview -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", interview.getId());
            map.put("domain", interview.getDomain());
            map.put("date", interview.getCreatedAt());
            map.put("isCompleted", interview.isCompleted());
            
            // Get User Email/Name
            if (interview.getUser() != null) {
                map.put("candidateEmail", interview.getUser().getEmail());
                // Try to find developer name
                developerRepository.findByUserId(interview.getUser().getId())
                    .ifPresent(dev -> map.put("candidateName", dev.getFullName()));
            } else {
                map.put("candidateEmail", "Unknown");
            }

            // Extract Report if available (Last message usually has the scorecard)
            List<String> history = interview.getChatHistory();
            if (!history.isEmpty()) {
                String lastMsg = history.get(history.size() - 1);
                if (lastMsg.contains("Scorecard")) {
                    map.put("report", lastMsg); // Full report text
                }
            }
            
            return map;
        }).collect(Collectors.toList());

        return ResponseEntity.ok(result);
    }
}