package com.project.marketplace.controller;

import com.project.marketplace.entity.*;
import com.project.marketplace.repository.*;
import com.project.marketplace.service.EmailService;
import com.project.marketplace.dto.response.MessageResponse;
import com.project.marketplace.security.services.UserDetailsImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

@RestController
@RequestMapping("/api/resources")
public class ResourceController {

    @Autowired
    private StudyMaterialRepository materialRepository;

    @Autowired
    private DailyQuestionRepository questionRepository;

    @Autowired
    private DeveloperRepository developerRepository;

    @Autowired
    private UserRepository userRepository; // To fetch all devs for email

    @Autowired
    private EmailService emailService; // For notifications

    // Helper to get current developer
    private Developer getCurrentDev() {
        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return developerRepository.findByUserId(userDetails.getId())
                .orElseThrow(() -> new RuntimeException("Developer not found"));
    }

    // --- 1. STUDY MATERIALS ---
    
    @GetMapping("/materials")
    public ResponseEntity<List<StudyMaterial>> getAllMaterials() {
        return ResponseEntity.ok(materialRepository.findAll());
    }

    // Admin Only: Add Material
    @PostMapping("/admin/add-material")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> addMaterial(@RequestBody StudyMaterial material) {
        materialRepository.save(material);
        return ResponseEntity.ok(new MessageResponse("Study Material Added!"));
    }

    // --- 2. DAILY DSA QUESTION ---

    @GetMapping("/daily-question")
    public ResponseEntity<DailyQuestion> getDailyQuestion() {
        // Return today's question, or the latest one
        return questionRepository.findTopByOrderByDateAddedDesc()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.noContent().build());
    }

    // Admin Only: Post Daily Question & Notify
    @PostMapping("/admin/add-daily-question")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> addDailyQuestion(@RequestBody DailyQuestion question) {
        questionRepository.save(question);

        // --- NOTIFY ALL DEVELOPERS ---
        // Warning: In production with many users, use a background job/queue for this
        new Thread(() -> {
            List<User> allDevs = userRepository.findAll().stream()
                .filter(u -> u.getRole() == ERole.ROLE_DEVELOPER)
                .toList();

            for (User u : allDevs) {
                try {
                    emailService.sendSimpleMessage(
                        u.getEmail(), 
                        "🔥 Daily DSA Challenge: " + question.getTitle(), 
                        "New Daily Question Added!\n\nTopic: " + question.getTitle() + 
                        "\nDifficulty: " + question.getDifficulty() + 
                        "\n\nSolve it now on ProjectHub to boost your placement score!"
                    );
                } catch (Exception e) {
                    System.err.println("Failed to email " + u.getEmail());
                }
            }
        }).start();

        return ResponseEntity.ok(new MessageResponse("Daily Question Posted & Notification Sent!"));
    }

    // Developer: Mark as Solved
    @PostMapping("/solve/{questionId}")
    @PreAuthorize("hasRole('DEVELOPER')")
    public ResponseEntity<?> markQuestionSolved(@PathVariable Long questionId) {
        Developer dev = getCurrentDev();
        
        if (dev.getSolvedQuestionIds().contains(questionId)) {
            return ResponseEntity.badRequest().body(new MessageResponse("You have already solved this question!"));
        }

        // Add to solved set
        dev.getSolvedQuestionIds().add(questionId);
        // Increment Score
        dev.setPlacementScore(dev.getPlacementScore() + 1);
        
        developerRepository.save(dev);

        return ResponseEntity.ok(new MessageResponse("Correct! +1 Score Added. Total Score: " + dev.getPlacementScore()));
    }
    
    // Get current Dev Score
    @GetMapping("/my-score")
    @PreAuthorize("hasRole('DEVELOPER')")
    public ResponseEntity<?> getMyScore() {
        return ResponseEntity.ok(new java.util.HashMap<String, Integer>(){{
            put("score", getCurrentDev().getPlacementScore());
        }});
    }
}