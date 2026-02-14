package com.project.marketplace.controller;

import com.project.marketplace.entity.MockInterview;
import com.project.marketplace.entity.User;
import com.project.marketplace.repository.MockInterviewRepository;
import com.project.marketplace.repository.UserRepository;
import com.project.marketplace.security.services.UserDetailsImpl;
import com.project.marketplace.service.AIInterviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/interview")
public class InterviewController {

    @Autowired
    private MockInterviewRepository interviewRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AIInterviewService aiService;

    private User getCurrentUser() {
        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return userRepository.findById(userDetails.getId()).orElseThrow();
    }

    // Start New Interview
    @PostMapping("/start")
    public ResponseEntity<?> startInterview(@RequestParam String domain) {
        User user = getCurrentUser();
        MockInterview interview = new MockInterview();
        interview.setUser(user);
        interview.setDomain(domain);
        
        // Initial Greeting from AI
        String initialPrompt = "Start the interview for " + domain + ". Introduce yourself as AI Interviewer and ask the first basic question.";
        String aiResponse = aiService.getAIResponse(interview, "Hi, I am ready for the interview.");
        
        // (Note: getAIResponse saves the interview, so we just return it)
        return ResponseEntity.ok(interviewRepository.save(interview)); // Return full object with ID
    }

    // Submit Answer
    @PostMapping("/{id}/answer")
    public ResponseEntity<?> submitAnswer(@PathVariable Long id, @RequestBody Map<String, String> payload) {
        MockInterview interview = interviewRepository.findById(id).orElseThrow();
        
        // Check if terminated
        if (interview.isTerminated()) {
            return ResponseEntity.badRequest().body("Interview Terminated due to cheating.");
        }
        
        String userAns = payload.get("answer");
        String aiResponse = aiService.getAIResponse(interview, userAns);
        
        Map<String, Object> response = new HashMap<>();
        response.put("aiResponse", aiResponse);
        response.put("currentRound", interview.getCurrentRound());
        response.put("isCompleted", interview.isCompleted());
        
        return ResponseEntity.ok(response);
    }

    // Report Warning (Tab Switch)
    @PostMapping("/{id}/warning")
    public ResponseEntity<?> reportWarning(@PathVariable Long id) {
        MockInterview interview = interviewRepository.findById(id).orElseThrow();
        interview.setTabSwitchCount(interview.getTabSwitchCount() + 1);
        
        if (interview.getTabSwitchCount() > 3) {
            interview.setTerminated(true);
            interviewRepository.save(interview);
            return ResponseEntity.ok("TERMINATED");
        }
        
        interviewRepository.save(interview);
        return ResponseEntity.ok("WARNING: " + interview.getTabSwitchCount() + "/3");
    }
}