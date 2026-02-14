//
//
//package com.project.marketplace.controller;
//
//import com.project.marketplace.entity.*;
//import com.project.marketplace.repository.*;
//import com.project.marketplace.dto.response.MessageResponse;
//import com.project.marketplace.security.services.UserDetailsImpl;
//import org.springframework.beans.factory.annotation.Autowired;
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
//@RequestMapping("/api/institution")
//public class InstitutionController {
//
//    @Autowired
//    private InstitutionRepository institutionRepository;
//    @Autowired
//    private UserRepository userRepository;
//    @Autowired
//    private DeveloperRepository developerRepository;
//    @Autowired
//    private ApplicationRepository applicationRepository;
//
//    private Institution getCurrentInstitution() {
//        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
//        return institutionRepository.findByUserId(userDetails.getId())
//                .orElseThrow(() -> new RuntimeException("Institution not found"));
//    }
//
//    @GetMapping("/profile")
//    public ResponseEntity<Institution> getProfile() {
//        return ResponseEntity.ok(getCurrentInstitution());
//    }
//    
//    @PutMapping("/profile")
//    public ResponseEntity<?> updateProfile(@RequestBody Institution updatedData) {
//        Institution institution = getCurrentInstitution();
//        institution.setInstitutionName(updatedData.getInstitutionName());
//        institution.setWebsite(updatedData.getWebsite());
//        if (updatedData.getAccessCode() != null && !updatedData.getAccessCode().isEmpty()) {
//            institution.setAccessCode(updatedData.getAccessCode());
//        }
//        institutionRepository.save(institution);
//        return ResponseEntity.ok(new MessageResponse("Updated"));
//    }
//
//    // --- 1. PENDING STUDENTS (By Access Code) ---
//    @GetMapping("/students/pending")
//    public ResponseEntity<?> getPendingStudents() {
//        Institution currentInst = getCurrentInstitution();
//        String myCode = currentInst.getAccessCode(); 
//        
//        System.out.println("Fetching PENDING students for Code: " + myCode);
//
//        // Query by Code
//        List<Developer> pendingDevs = developerRepository.findByAccessCodeAndStatus(
//                myCode, VerificationStatus.PENDING);
//
//        List<Map<String, Object>> result = new ArrayList<>();
//        for (Developer dev : pendingDevs) {
//            Map<String, Object> map = new HashMap<>();
//            map.put("id", dev.getUser().getId());
//            map.put("fullName", dev.getFullName());
//            map.put("email", dev.getUser().getEmail());
//            map.put("skills", dev.getSkills());
//            result.add(map);
//        }
//        return ResponseEntity.ok(result);
//    }
//
//    // --- 2. APPROVED STUDENTS (By Access Code) ---
//    @GetMapping("/students/approved")
//    public ResponseEntity<?> getApprovedStudents() {
//        Institution currentInst = getCurrentInstitution();
//        String myCode = currentInst.getAccessCode(); 
//
//        System.out.println("Fetching APPROVED students for Code: " + myCode);
//
//        // Query by Code
//        List<Developer> approvedDevs = developerRepository.findByAccessCodeAndStatus(
//                myCode, VerificationStatus.APPROVED);
//
//        List<Map<String, Object>> result = new ArrayList<>();
//        for (Developer dev : approvedDevs) {
//            Map<String, Object> data = new HashMap<>();
//            data.put("id", dev.getId());
//            data.put("fullName", dev.getFullName());
//            data.put("email", dev.getUser().getEmail());
//            data.put("skills", dev.getSkills());
//            
//            // Stats
//            List<Application> apps = applicationRepository.findByDeveloperId(dev.getId());
//            data.put("totalApplications", apps.size());
//            long completedCount = apps.stream()
//                    .filter(a -> a.getStatus() == Application.ApplicationStatus.ACCEPTED)
//                    .count();
//            data.put("completedProjects", completedCount);
//
//            // Last project info
//            if(!apps.isEmpty() && apps.get(0).getProject() != null) {
//                data.put("lastProject", apps.get(0).getProject().getTitle());
//                data.put("lastProjectStatus", apps.get(0).getStatus());
//            } else {
//                data.put("lastProject", "None");
//                data.put("lastProjectStatus", "N/A");
//            }
//
//            result.add(data);
//        }
//        return ResponseEntity.ok(result);
//    }
//    
//    // --- 3. ACTION (Accept/Reject) ---
//    @PostMapping("/student/{userId}/action")
//    public ResponseEntity<?> handleStudentAction(@PathVariable Long userId, @RequestParam String action) {
//        User studentUser = userRepository.findById(userId)
//                .orElseThrow(() -> new RuntimeException("User not found"));
//
//        // Code Match Check
//        Institution currentInst = getCurrentInstitution();
//        
//        // Ensure enteredAccessCode is not null before comparison
//        if (studentUser.getEnteredAccessCode() == null || !currentInst.getAccessCode().equals(studentUser.getEnteredAccessCode())) {
//             return ResponseEntity.status(403).body(new MessageResponse("Student access code mismatch or missing"));
//        }
//
//        if ("ACCEPT".equalsIgnoreCase(action)) {
//            studentUser.setInstitutionStatus(VerificationStatus.APPROVED);
//            // Link officially (optional but good for data consistency)
//            studentUser.setInstitution(currentInst);
//            userRepository.save(studentUser);
//            return ResponseEntity.ok(new MessageResponse("Student Accepted!"));
//        } else if ("REJECT".equalsIgnoreCase(action)) {
//            studentUser.setEnteredAccessCode(null); 
//            studentUser.setInstitutionStatus(null); 
//            studentUser.setInstitution(null);
//            userRepository.save(studentUser);
//            return ResponseEntity.ok(new MessageResponse("Student Rejected!"));
//        }
//        return ResponseEntity.badRequest().body(new MessageResponse("Invalid Action"));
//    }
//    
//    // --- 4. ALL STUDENTS (By Access Code - For Dashboard if needed) ---
//    @GetMapping("/students")
//    public ResponseEntity<?> getMyStudents() {
//        Institution currentInst = getCurrentInstitution();
//        List<Developer> myStudents = developerRepository.findAllByEnteredAccessCode(currentInst.getAccessCode());
//        
//        // Optional: Convert to DTO if needed, currently returning raw list for simplicity
//        return ResponseEntity.ok(myStudents); 
//    }
//}
//


//package com.project.marketplace.controller;
//
//import com.project.marketplace.entity.*;
//import com.project.marketplace.repository.*;
//import com.project.marketplace.dto.response.MessageResponse;
//import com.project.marketplace.security.services.UserDetailsImpl;
//import org.springframework.beans.factory.annotation.Autowired;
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
//@RequestMapping("/api/institution")
//public class InstitutionController {
//
//    @Autowired
//    private InstitutionRepository institutionRepository;
//    @Autowired
//    private UserRepository userRepository;
//    @Autowired
//    private DeveloperRepository developerRepository;
//    @Autowired
//    private ApplicationRepository applicationRepository;
//
//    private Institution getCurrentInstitution() {
//        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
//        return institutionRepository.findByUserId(userDetails.getId())
//                .orElseThrow(() -> new RuntimeException("Institution not found"));
//    }
//
//    @GetMapping("/profile")
//    public ResponseEntity<Institution> getProfile() {
//        return ResponseEntity.ok(getCurrentInstitution());
//    }
//    
//    @PutMapping("/profile")
//    public ResponseEntity<?> updateProfile(@RequestBody Institution updatedData) {
//        Institution institution = getCurrentInstitution();
//        institution.setInstitutionName(updatedData.getInstitutionName());
//        institution.setWebsite(updatedData.getWebsite());
//        if (updatedData.getAccessCode() != null && !updatedData.getAccessCode().isEmpty()) {
//            institution.setAccessCode(updatedData.getAccessCode());
//        }
//        institutionRepository.save(institution);
//        return ResponseEntity.ok(new MessageResponse("Updated"));
//    }
//
//    // --- 1. PENDING STUDENTS (Updated to send both IDs) ---
//    @GetMapping("/students/pending")
//    public ResponseEntity<?> getPendingStudents() {
//        Institution currentInst = getCurrentInstitution();
//        String myCode = currentInst.getAccessCode(); 
//        
//        List<Developer> pendingDevs = developerRepository.findByAccessCodeAndStatus(
//                myCode, VerificationStatus.PENDING);
//
//        List<Map<String, Object>> result = new ArrayList<>();
//        for (Developer dev : pendingDevs) {
//            Map<String, Object> map = new HashMap<>();
//            map.put("userId", dev.getUser().getId()); // Action ke liye
//            map.put("developerId", dev.getId());      // View Profile ke liye
//            map.put("fullName", dev.getFullName());
//            map.put("email", dev.getUser().getEmail());
//            map.put("skills", dev.getSkills());
//            result.add(map);
//        }
//        return ResponseEntity.ok(result);
//    }
//
//    // --- 2. APPROVED STUDENTS (Updated to send both IDs) ---
//    @GetMapping("/students/approved")
//    public ResponseEntity<?> getApprovedStudents() {
//        Institution currentInst = getCurrentInstitution();
//        String myCode = currentInst.getAccessCode(); 
//
//        List<Developer> approvedDevs = developerRepository.findByAccessCodeAndStatus(
//                myCode, VerificationStatus.APPROVED);
//
//        List<Map<String, Object>> result = new ArrayList<>();
//        for (Developer dev : approvedDevs) {
//            Map<String, Object> data = new HashMap<>();
//            data.put("userId", dev.getUser().getId()); // Action (Delete) ke liye
//            data.put("developerId", dev.getId());      // View Profile ke liye
//            data.put("fullName", dev.getFullName());
//            data.put("email", dev.getUser().getEmail());
//            data.put("skills", dev.getSkills());
//            
//            // Stats
//            List<Application> apps = applicationRepository.findByDeveloperId(dev.getId());
//            data.put("totalApplications", apps.size());
//            long completedCount = apps.stream()
//                    .filter(a -> a.getStatus() == Application.ApplicationStatus.ACCEPTED)
//                    .count();
//            data.put("completedProjects", completedCount);
//
//            if(!apps.isEmpty() && apps.get(0).getProject() != null) {
//                data.put("lastProject", apps.get(0).getProject().getTitle());
//                data.put("lastProjectStatus", apps.get(0).getStatus());
//            } else {
//                data.put("lastProject", "None");
//                data.put("lastProjectStatus", "N/A");
//            }
//
//            result.add(data);
//        }
//        return ResponseEntity.ok(result);
//    }
//    
//    // --- 3. ACTION (Accept/Reject) ---
//    @PostMapping("/student/{userId}/action")
//    public ResponseEntity<?> handleStudentAction(@PathVariable Long userId, @RequestParam String action) {
//        User studentUser = userRepository.findById(userId)
//                .orElseThrow(() -> new RuntimeException("User not found"));
//
//        Institution currentInst = getCurrentInstitution();
//        
//        if (studentUser.getEnteredAccessCode() == null || !currentInst.getAccessCode().equals(studentUser.getEnteredAccessCode())) {
//             return ResponseEntity.status(403).body(new MessageResponse("Student access code mismatch"));
//        }
//
//        if ("ACCEPT".equalsIgnoreCase(action)) {
//            studentUser.setInstitutionStatus(VerificationStatus.APPROVED);
//            studentUser.setInstitution(currentInst);
//            userRepository.save(studentUser);
//            return ResponseEntity.ok(new MessageResponse("Student Accepted!"));
//        } else if ("REJECT".equalsIgnoreCase(action)) {
//            // Reject or Remove student
//            studentUser.setEnteredAccessCode(null); 
//            studentUser.setInstitutionStatus(null); 
//            studentUser.setInstitution(null);
//            userRepository.save(studentUser);
//            return ResponseEntity.ok(new MessageResponse("Student Removed/Rejected!"));
//        }
//        return ResponseEntity.badRequest().body(new MessageResponse("Invalid Action"));
//    }
//    
//    @GetMapping("/students")
//    public ResponseEntity<?> getMyStudents() {
//        Institution currentInst = getCurrentInstitution();
//        List<Developer> myStudents = developerRepository.findAllByEnteredAccessCode(currentInst.getAccessCode());
//        return ResponseEntity.ok(myStudents); 
//    }
//}

package com.project.marketplace.controller;

import com.project.marketplace.entity.*;
import com.project.marketplace.repository.*;
import com.project.marketplace.dto.response.MessageResponse;
import com.project.marketplace.security.services.UserDetailsImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@RestController
@RequestMapping("/api/institution")
public class InstitutionController {

    @Autowired
    private InstitutionRepository institutionRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private DeveloperRepository developerRepository;
    @Autowired
    private ApplicationRepository applicationRepository;

    // ================= FIXED METHOD =================
    private Institution getCurrentInstitution() {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !(authentication.getPrincipal() instanceof UserDetailsImpl)) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid authentication"
            );
        }

        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();

        // ✅ ROLE CHECK (IMPORTANT)
        if (!"ROLE_INSTITUTION".equals(userDetails.getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only institution users can access this resource"
            );
        }

        // ✅ SAFE LOOKUP (NO RuntimeException)
        return institutionRepository.findByUserId(userDetails.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Institution not found for this user"
                ));
    }
    // =================================================

    @GetMapping("/profile")
    public ResponseEntity<Institution> getProfile() {
        return ResponseEntity.ok(getCurrentInstitution());
    }

    @PutMapping("/profile")
    public ResponseEntity<?> updateProfile(@RequestBody Institution updatedData) {

        Institution institution = getCurrentInstitution();

        institution.setInstitutionName(updatedData.getInstitutionName());
        institution.setWebsite(updatedData.getWebsite());

        if (updatedData.getAccessCode() != null && !updatedData.getAccessCode().isEmpty()) {
            institution.setAccessCode(updatedData.getAccessCode());
        }

        institutionRepository.save(institution);

        return ResponseEntity.ok(new MessageResponse("Institution profile updated successfully"));
    }

    // ---------- PENDING STUDENTS ----------
    @GetMapping("/students/pending")
    public ResponseEntity<?> getPendingStudents() {

        Institution currentInst = getCurrentInstitution();
        String myCode = currentInst.getAccessCode();

        List<Developer> pendingDevs =
                developerRepository.findByAccessCodeAndStatus(myCode, VerificationStatus.PENDING);

        List<Map<String, Object>> result = new ArrayList<>();

        for (Developer dev : pendingDevs) {
            Map<String, Object> map = new HashMap<>();
            map.put("userId", dev.getUser().getId());
            map.put("developerId", dev.getId());
            map.put("fullName", dev.getFullName());
            map.put("email", dev.getUser().getEmail());
            map.put("skills", dev.getSkills());
            result.add(map);
        }

        return ResponseEntity.ok(result);
    }

    // ---------- APPROVED STUDENTS ----------
    @GetMapping("/students/approved")
    public ResponseEntity<?> getApprovedStudents() {

        Institution currentInst = getCurrentInstitution();
        String myCode = currentInst.getAccessCode();

        List<Developer> approvedDevs =
                developerRepository.findByAccessCodeAndStatus(myCode, VerificationStatus.APPROVED);

        List<Map<String, Object>> result = new ArrayList<>();

        for (Developer dev : approvedDevs) {

            Map<String, Object> data = new HashMap<>();
            data.put("userId", dev.getUser().getId());
            data.put("developerId", dev.getId());
            data.put("fullName", dev.getFullName());
            data.put("email", dev.getUser().getEmail());
            data.put("skills", dev.getSkills());

            List<Application> apps =
                    applicationRepository.findByDeveloperId(dev.getId());

            data.put("totalApplications", apps.size());

            long completedCount = apps.stream()
                    .filter(a -> a.getStatus() == Application.ApplicationStatus.ACCEPTED)
                    .count();

            data.put("completedProjects", completedCount);

            if (!apps.isEmpty() && apps.get(0).getProject() != null) {
                data.put("lastProject", apps.get(0).getProject().getTitle());
                data.put("lastProjectStatus", apps.get(0).getStatus());
            } else {
                data.put("lastProject", "None");
                data.put("lastProjectStatus", "N/A");
            }

            result.add(data);
        }

        return ResponseEntity.ok(result);
    }

    // ---------- ACCEPT / REJECT STUDENT ----------
    @PostMapping("/student/{userId}/action")
    public ResponseEntity<?> handleStudentAction(
            @PathVariable Long userId,
            @RequestParam String action) {

        User studentUser = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Student user not found"
                ));

        Institution currentInst = getCurrentInstitution();

        if (studentUser.getEnteredAccessCode() == null ||
                !currentInst.getAccessCode().equals(studentUser.getEnteredAccessCode())) {

            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new MessageResponse("Student access code mismatch"));
        }

        if ("ACCEPT".equalsIgnoreCase(action)) {

            studentUser.setInstitutionStatus(VerificationStatus.APPROVED);
            studentUser.setInstitution(currentInst);
            userRepository.save(studentUser);

            return ResponseEntity.ok(new MessageResponse("Student accepted successfully"));

        } else if ("REJECT".equalsIgnoreCase(action)) {

            studentUser.setEnteredAccessCode(null);
            studentUser.setInstitutionStatus(null);
            studentUser.setInstitution(null);
            userRepository.save(studentUser);

            return ResponseEntity.ok(new MessageResponse("Student rejected/removed successfully"));
        }

        return ResponseEntity.badRequest()
                .body(new MessageResponse("Invalid action"));
    }

    @GetMapping("/students")
    public ResponseEntity<?> getMyStudents() {

        Institution currentInst = getCurrentInstitution();
        List<Developer> myStudents =
                developerRepository.findAllByEnteredAccessCode(currentInst.getAccessCode());

        return ResponseEntity.ok(myStudents);
    }
}

