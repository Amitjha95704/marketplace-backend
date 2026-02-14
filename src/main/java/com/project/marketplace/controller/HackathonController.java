//
//
//package com.project.marketplace.controller;
//
//import com.project.marketplace.entity.HackathonRequest;
//import com.project.marketplace.entity.User;
//import com.project.marketplace.entity.Developer;
//import com.project.marketplace.repository.HackathonRepository;
//import com.project.marketplace.repository.UserRepository;
//import com.project.marketplace.repository.DeveloperRepository;
//import com.project.marketplace.security.services.UserDetailsImpl;
//import com.project.marketplace.service.EmailService;
//import com.project.marketplace.dto.response.MessageResponse;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.security.core.Authentication;
//import org.springframework.security.core.context.SecurityContextHolder;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.ArrayList;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//
//@RestController
//@RequestMapping("/api/hackathon")
//public class HackathonController {
//
//    @Autowired
//    private HackathonRepository hackathonRepository;
//    
//    @Autowired
//    private UserRepository userRepository;
//
//    @Autowired
//    private DeveloperRepository developerRepository; // Added to fetch names
//
//    @Autowired
//    private EmailService emailService;
//
//    private User getCurrentUser() {
//        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
//        return userRepository.findById(userDetails.getId())
//                .orElseThrow(() -> new RuntimeException("User not found"));
//    }
//
//    // --- 1. GET ALL REQUESTS (With Developer Names) ---
//    @GetMapping("/all")
//    public ResponseEntity<List<Map<String, Object>>> getAllRequests() {
//        List<HackathonRequest> requests = hackathonRepository.findAllByOrderByCreatedAtDesc();
//        List<Map<String, Object>> responseList = new ArrayList<>();
//
//        for (HackathonRequest req : requests) {
//            Map<String, Object> map = new HashMap<>();
//            map.put("id", req.getId());
//            map.put("hackathonName", req.getHackathonName());
//            map.put("description", req.getDescription());
//            map.put("lookingFor", req.getLookingFor());
//            map.put("teamSize", req.getTeamSize());
//            map.put("contactEmail", req.getContactEmail());
//            map.put("createdAt", req.getCreatedAt());
//
//            // Organizer Details
//            Map<String, Object> orgMap = new HashMap<>();
//            orgMap.put("id", req.getOrganizer().getId());
//            orgMap.put("email", req.getOrganizer().getEmail());
//            
//            // Fetch Developer Name using User ID
//            developerRepository.findByUserId(req.getOrganizer().getId()).ifPresent(dev -> {
//                orgMap.put("fullName", dev.getFullName());
//            });
//            
//            // If name not found (e.g., if organizer is not a dev), fallback logic is handled in frontend
//            
//            map.put("organizer", orgMap);
//            responseList.add(map);
//        }
//        return ResponseEntity.ok(responseList);
//    }
//
//    // --- 2. POST NEW REQUEST ---
//    @PostMapping("/create")
//    public ResponseEntity<?> createRequest(@RequestBody HackathonRequest request) {
//        User user = getCurrentUser();
//        request.setOrganizer(user);
//        
//        // Ensure contact email is set
//        if(request.getContactEmail() == null || request.getContactEmail().isEmpty()) {
//            request.setContactEmail(user.getEmail());
//        }
//
//        hackathonRepository.save(request);
//        return ResponseEntity.ok(new MessageResponse("Hackathon team request posted successfully!"));
//    }
//
//    // --- 3. UPDATE REQUEST ---
//    @PutMapping("/update/{id}")
//    public ResponseEntity<?> updateRequest(@PathVariable Long id, @RequestBody HackathonRequest updatedData) {
//        HackathonRequest request = hackathonRepository.findById(id)
//                .orElseThrow(() -> new RuntimeException("Request not found"));
//        
//        User user = getCurrentUser();
//
//        // Check if current user is the owner
//        if (!request.getOrganizer().getId().equals(user.getId())) {
//            return ResponseEntity.status(HttpStatus.FORBIDDEN)
//                    .body(new MessageResponse("You are not authorized to edit this request."));
//        }
//
//        // Update fields
//        request.setHackathonName(updatedData.getHackathonName());
//        request.setDescription(updatedData.getDescription());
//        request.setLookingFor(updatedData.getLookingFor());
//        request.setTeamSize(updatedData.getTeamSize());
//        request.setContactEmail(updatedData.getContactEmail());
//
//        hackathonRepository.save(request);
//        return ResponseEntity.ok(new MessageResponse("Request updated successfully!"));
//    }
//
//    // --- 4. DELETE REQUEST ---
//    @DeleteMapping("/delete/{id}")
//    public ResponseEntity<?> deleteRequest(@PathVariable Long id) {
//        HackathonRequest request = hackathonRepository.findById(id)
//                .orElseThrow(() -> new RuntimeException("Request not found"));
//        
//        User user = getCurrentUser();
//
//        // Check if current user is the owner
//        if (!request.getOrganizer().getId().equals(user.getId())) {
//            return ResponseEntity.status(HttpStatus.FORBIDDEN)
//                    .body(new MessageResponse("You are not authorized to delete this request."));
//        }
//
//        hackathonRepository.delete(request);
//        return ResponseEntity.ok(new MessageResponse("Request deleted successfully!"));
//    }
//
//    // --- 5. APPLY TO JOIN (SEND EMAIL) ---
//    @PostMapping("/{id}/join")
//    public ResponseEntity<?> joinTeam(@PathVariable Long id, @RequestParam String message) {
//        HackathonRequest request = hackathonRepository.findById(id)
//                .orElseThrow(() -> new RuntimeException("Request not found"));
//        
//        User applicantUser = getCurrentUser();
//        String applicantName = applicantUser.getEmail(); // Default fallback
//        
//        // Try to get applicant's real name
//        Developer applicantDev = developerRepository.findByUserId(applicantUser.getId()).orElse(null);
//        if (applicantDev != null) {
//            applicantName = applicantDev.getFullName();
//        }
//
//        // Send Email to Organizer
//        String subject = "New Teammate Request for: " + request.getHackathonName();
//        String text = "Hi,\n\n"
//                    + "A developer, " + applicantName + " (" + applicantUser.getEmail() + "), wants to join your team for '" + request.getHackathonName() + "'.\n\n"
//                    + "Message from Applicant:\n" + message + "\n\n"
//                    + "You can reply to this email to connect with them.";
//        
//        emailService.sendSimpleMessage(request.getContactEmail(), subject, text);
//
//        return ResponseEntity.ok(new MessageResponse("Request sent to the team leader via email!"));
//    }
//}

//package com.project.marketplace.controller;
//
//import com.project.marketplace.entity.HackathonRequest;
//import com.project.marketplace.entity.HackathonEvent; // <-- NEW IMPORT
//import com.project.marketplace.entity.User;
//import com.project.marketplace.entity.Developer;
//import com.project.marketplace.repository.HackathonRepository;
//import com.project.marketplace.repository.HackathonEventRepository; // <-- NEW IMPORT
//import com.project.marketplace.repository.UserRepository;
//import com.project.marketplace.repository.DeveloperRepository;
//import com.project.marketplace.security.services.UserDetailsImpl;
//import com.project.marketplace.service.EmailService;
//import com.project.marketplace.dto.response.MessageResponse;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.security.access.prepost.PreAuthorize; // Import PreAuthorize
//import org.springframework.security.core.Authentication;
//import org.springframework.security.core.context.SecurityContextHolder;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.ArrayList;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//
//@RestController
//@RequestMapping("/api/hackathon")
//public class HackathonController {
//
//    @Autowired
//    private HackathonRepository hackathonRepository;
//    
//    @Autowired
//    private HackathonEventRepository eventRepository; // <-- AUTOWIRE
//
//    @Autowired
//    private UserRepository userRepository;
//
//    @Autowired
//    private DeveloperRepository developerRepository;
//
//    @Autowired
//    private EmailService emailService;
//
//    private User getCurrentUser() {
//        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
//        return userRepository.findById(userDetails.getId())
//                .orElseThrow(() -> new RuntimeException("User not found"));
//    }
//
//    // ==========================================
//    // SECTION 1: TEAM FORMATION REQUESTS (SQUADS)
//    // ==========================================
//
//    @GetMapping("/all")
//    public ResponseEntity<List<Map<String, Object>>> getAllRequests() {
//        List<HackathonRequest> requests = hackathonRepository.findAllByOrderByCreatedAtDesc();
//        List<Map<String, Object>> responseList = new ArrayList<>();
//
//        for (HackathonRequest req : requests) {
//            Map<String, Object> map = new HashMap<>();
//            map.put("id", req.getId());
//            map.put("hackathonName", req.getHackathonName());
//            map.put("description", req.getDescription());
//            map.put("lookingFor", req.getLookingFor());
//            map.put("teamSize", req.getTeamSize());
//            map.put("contactEmail", req.getContactEmail());
//            map.put("createdAt", req.getCreatedAt());
//
//            Map<String, Object> orgMap = new HashMap<>();
//            orgMap.put("id", req.getOrganizer().getId());
//            orgMap.put("email", req.getOrganizer().getEmail());
//            
//            // Try to find developer name
//            developerRepository.findByUserId(req.getOrganizer().getId()).ifPresent(dev -> {
//                orgMap.put("fullName", dev.getFullName());
//            });
//            
//            map.put("organizer", orgMap);
//            responseList.add(map);
//        }
//        return ResponseEntity.ok(responseList);
//    }
//
//    @PostMapping("/create")
//    public ResponseEntity<?> createRequest(@RequestBody HackathonRequest request) {
//        User user = getCurrentUser();
//        request.setOrganizer(user);
//        
//        // If contact email not provided, use user email
//        if(request.getContactEmail() == null || request.getContactEmail().isEmpty()) {
//            request.setContactEmail(user.getEmail());
//        }
//
//        hackathonRepository.save(request);
//        return ResponseEntity.ok(new MessageResponse("Hackathon team request posted successfully!"));
//    }
//
//    @PutMapping("/update/{id}")
//    public ResponseEntity<?> updateRequest(@PathVariable Long id, @RequestBody HackathonRequest updatedData) {
//        HackathonRequest request = hackathonRepository.findById(id)
//                .orElseThrow(() -> new RuntimeException("Request not found"));
//        
//        User user = getCurrentUser();
//
//        // Check if current user is the owner
//        if (!request.getOrganizer().getId().equals(user.getId())) {
//            return ResponseEntity.status(HttpStatus.FORBIDDEN)
//                    .body(new MessageResponse("You are not authorized to edit this request."));
//        }
//
//        // Update fields
//        request.setHackathonName(updatedData.getHackathonName());
//        request.setDescription(updatedData.getDescription());
//        request.setLookingFor(updatedData.getLookingFor());
//        request.setTeamSize(updatedData.getTeamSize());
//        request.setContactEmail(updatedData.getContactEmail());
//
//        hackathonRepository.save(request);
//        return ResponseEntity.ok(new MessageResponse("Request updated successfully!"));
//    }
//
//    @DeleteMapping("/delete/{id}")
//    public ResponseEntity<?> deleteRequest(@PathVariable Long id) {
//        HackathonRequest request = hackathonRepository.findById(id)
//                .orElseThrow(() -> new RuntimeException("Request not found"));
//        
//        User user = getCurrentUser();
//        
//        // Owner or Admin can delete
//        boolean isAdmin = user.getRole().name().equals("ROLE_ADMIN");
//
//        if (!request.getOrganizer().getId().equals(user.getId()) && !isAdmin) {
//            return ResponseEntity.status(HttpStatus.FORBIDDEN)
//                    .body(new MessageResponse("You are not authorized to delete this request."));
//        }
//
//        hackathonRepository.delete(request);
//        return ResponseEntity.ok(new MessageResponse("Request deleted successfully!"));
//    }
//
//    @PostMapping("/{id}/join")
//    public ResponseEntity<?> joinTeam(@PathVariable Long id, @RequestParam String message) {
//        HackathonRequest request = hackathonRepository.findById(id)
//                .orElseThrow(() -> new RuntimeException("Request not found"));
//        
//        User applicantUser = getCurrentUser();
//        String applicantName = applicantUser.getEmail(); // Default fallback
//        
//        // Try to get applicant's real name
//        Developer applicantDev = developerRepository.findByUserId(applicantUser.getId()).orElse(null);
//        if (applicantDev != null) {
//            applicantName = applicantDev.getFullName();
//        }
//
//        // Send Email to Organizer
//        String subject = "New Teammate Request for: " + request.getHackathonName();
//        String text = "Hi,\n\n"
//                    + "A developer, " + applicantName + " (" + applicantUser.getEmail() + "), wants to join your team for '" + request.getHackathonName() + "'.\n\n"
//                    + "Message from Applicant:\n" + message + "\n\n"
//                    + "You can reply to this email to connect with them.";
//        
//        emailService.sendSimpleMessage(request.getContactEmail(), subject, text);
//
//        return ResponseEntity.ok(new MessageResponse("Request sent to the team leader via email!"));
//    }
//
//    // ==========================================
//    // SECTION 2: OFFICIAL EVENTS (ADMIN ONLY)
//    // ==========================================
//
//    @GetMapping("/events/all")
//    public ResponseEntity<List<HackathonEvent>> getAllEvents() {
//        return ResponseEntity.ok(eventRepository.findAllByOrderByCreatedAtDesc());
//    }
//
//    @PostMapping("/events/create")
//    @PreAuthorize("hasRole('ADMIN')") // Sirf Admin kar sakta hai
//    public ResponseEntity<?> createEvent(@RequestBody HackathonEvent event) {
//        eventRepository.save(event);
//        return ResponseEntity.ok(new MessageResponse("Official Hackathon Event Posted!"));
//    }
//
//    @DeleteMapping("/events/delete/{id}")
//    @PreAuthorize("hasRole('ADMIN')")
//    public ResponseEntity<?> deleteEvent(@PathVariable Long id) {
//        eventRepository.deleteById(id);
//        return ResponseEntity.ok(new MessageResponse("Event deleted successfully!"));
//    }
//}

package com.project.marketplace.controller;

import com.project.marketplace.entity.*;
import com.project.marketplace.repository.*;
import com.project.marketplace.service.EmailService;
import com.project.marketplace.dto.response.MessageResponse;
import com.project.marketplace.security.services.UserDetailsImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@RestController
@RequestMapping("/api/hackathon")
public class HackathonController {

    @Autowired
    private HackathonRepository hackathonRepository; // Students ki team formation ke liye

    @Autowired
    private HackathonEventRepository eventRepository; // Official hackathons ke liye

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DeveloperRepository developerRepository;

    @Autowired
    private EmailService emailService;

    // Helper method: Filhaal login huye user ki details nikaalne ke liye
    private User getCurrentUser() {
        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return userRepository.findById(userDetails.getId())
                .orElseThrow(() -> new RuntimeException("User session not found"));
    }

    // ==========================================
    // SECTION 1: TEAM FORMATION REQUESTS (SQUADS)
    // ==========================================

    /**
     * Saare squad requests fetch karta hai.
     * Ismein organizer ka naam Developer profile se uthaya ja raha hai.
     */
    @GetMapping("/all")
    @Transactional(readOnly = true)
    public ResponseEntity<List<Map<String, Object>>> getAllRequests() {
        List<HackathonRequest> requests = hackathonRepository.findAllByOrderByCreatedAtDesc();
        List<Map<String, Object>> responseList = new ArrayList<>();

        for (HackathonRequest req : requests) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", req.getId());
            map.put("hackathonName", req.getHackathonName());
            map.put("description", req.getDescription());
            map.put("lookingFor", req.getLookingFor());
            map.put("teamSize", req.getTeamSize());
            map.put("contactEmail", req.getContactEmail());
            map.put("createdAt", req.getCreatedAt());

            // Organizer ki details map mein add karein
            Map<String, Object> orgMap = new HashMap<>();
            orgMap.put("id", req.getOrganizer().getId());
            orgMap.put("email", req.getOrganizer().getEmail());
            
            developerRepository.findByUserId(req.getOrganizer().getId()).ifPresent(dev -> {
                orgMap.put("fullName", dev.getFullName());
            });
            
            map.put("organizer", orgMap);
            responseList.add(map);
        }
        return ResponseEntity.ok(responseList);
    }

    // Naya Squad Request create karna
    @PostMapping("/create")
    @Transactional
    public ResponseEntity<?> createRequest(@RequestBody HackathonRequest request) {
        User user = getCurrentUser();
        request.setOrganizer(user);
        
        // Agar email nahi diya toh default user email use karein
        if(request.getContactEmail() == null || request.getContactEmail().isEmpty()) {
            request.setContactEmail(user.getEmail());
        }

        hackathonRepository.save(request);
        return ResponseEntity.ok(new MessageResponse("Squad finding request post ho gaya!"));
    }

    // Purane Squad Request ko update karna
    @PutMapping("/update/{id}")
    @Transactional
    public ResponseEntity<?> updateRequest(@PathVariable Long id, @RequestBody HackathonRequest updatedData) {
        HackathonRequest request = hackathonRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Squad not found"));
        
        User user = getCurrentUser();

        // Security check: Sirf owner hi edit kar sakta hai
        if (!request.getOrganizer().getId().equals(user.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new MessageResponse("Aap sirf apna squad request edit kar sakte hain."));
        }

        request.setHackathonName(updatedData.getHackathonName());
        request.setDescription(updatedData.getDescription());
        request.setLookingFor(updatedData.getLookingFor());
        request.setTeamSize(updatedData.getTeamSize());
        request.setContactEmail(updatedData.getContactEmail());

        hackathonRepository.save(request);
        return ResponseEntity.ok(new MessageResponse("Squad details update ho gayi hain!"));
    }

    // Squad Request ko delete karna
    @DeleteMapping("/delete/{id}")
    @Transactional
    public ResponseEntity<?> deleteRequest(@PathVariable Long id) {
        HackathonRequest request = hackathonRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Squad not found"));
        
        User user = getCurrentUser();
        boolean isAdmin = user.getRole() == ERole.ROLE_ADMIN;

        if (!request.getOrganizer().getId().equals(user.getId()) && !isAdmin) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new MessageResponse("Not authorized."));
        }

        hackathonRepository.delete(request);
        return ResponseEntity.ok(new MessageResponse("Squad request delete ho gaya."));
    }

    // Team join karne ke liye request bhejni (Email notify)
    @PostMapping("/{id}/join")
    public ResponseEntity<?> joinTeam(@PathVariable Long id, @RequestParam String message) {
        HackathonRequest request = hackathonRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Squad request not found"));
        
        User applicant = getCurrentUser();
        String applicantName = developerRepository.findByUserId(applicant.getId())
                .map(Developer::getFullName).orElse(applicant.getEmail());

        // Notify Team Leader via Email
        String subject = "New Squad Interest: " + request.getHackathonName();
        String text = "Hi,\n\nDeveloper " + applicantName + " (" + applicant.getEmail() + ") aapki team join karne mein interested hain.\n\n"
                    + "Message from Applicant:\n" + message;
        
        emailService.sendSimpleMessage(request.getContactEmail(), subject, text);

        return ResponseEntity.ok(new MessageResponse("Aapka message team leader ko bhej diya gaya hai!"));
    }

    // ==========================================
    // SECTION 2: OFFICIAL EVENTS (ADMIN ONLY)
    // ==========================================

    /**
     * Saare official events layein (FIX: Uses Event Repository)
     */
    @GetMapping("/events/all")
    public ResponseEntity<List<HackathonEvent>> getAllEvents() {
        return ResponseEntity.ok(eventRepository.findAllByOrderByCreatedAtDesc());
    }

    /**
     * Search functionality based on City and State.
     */
    @GetMapping("/events/search")
    public ResponseEntity<List<HackathonEvent>> searchEvents(
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String city) {
        
        String stateParam = (state != null && !state.trim().isEmpty()) ? state.trim() : null;
        String cityParam = (city != null && !city.trim().isEmpty()) ? city.trim() : null;
        
        return ResponseEntity.ok(eventRepository.searchEvents(stateParam, cityParam));
    }

    // Admin dwara naya official event post karna
    @PostMapping("/events/create")
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public ResponseEntity<?> createEvent(@RequestBody HackathonEvent event) {
        try {
            eventRepository.save(event);
            return ResponseEntity.ok(new MessageResponse("Official Hackathon Event Broadcast Ho Gaya!"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new MessageResponse("Error posting event: " + e.getMessage()));
        }
    }

    // Admin dwara official event delete karna
    @DeleteMapping("/events/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public ResponseEntity<?> deleteEvent(@PathVariable Long id) {
        if (!eventRepository.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new MessageResponse("Event nahi mila."));
        }
        eventRepository.deleteById(id);
        return ResponseEntity.ok(new MessageResponse("Official Event remove kar diya gaya hai."));
    }
}