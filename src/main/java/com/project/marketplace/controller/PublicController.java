//
//
//package com.project.marketplace.controller;
//
//import com.project.marketplace.dto.response.DeveloperProfileDto;
//import com.project.marketplace.entity.Application;
//import com.project.marketplace.entity.Developer;
//import com.project.marketplace.repository.ApplicationRepository;
//import com.project.marketplace.repository.DeveloperRepository;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.PathVariable;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
//
//import java.util.List;
//
///**
// * Yeh Controller public-facing data (jaise developer profiles) ke liye hai
// * jise koi bhi logged-in user (jaise ek Organization) dekh sakta hai.
// */
//@RestController
//@RequestMapping("/api/public")
//public class PublicController {
//
//    @Autowired
//    private DeveloperRepository developerRepository;
//
//    @Autowired
//    private ApplicationRepository applicationRepository; // <-- Verified Projects fetch karne ke liye
//
//    /**
//     * GET /api/public/developer/{id}
//     * Fetches the public profile for a single developer by their ID.
//     * Includes verified completed projects.
//     */
//    @GetMapping("/developer/{id}")
//    public ResponseEntity<DeveloperProfileDto> getDeveloperProfile(@PathVariable Long id) {
//        
//        // 1. Developer ko ID se dhoondein
//        Developer developer = developerRepository.findById(id)
//                .orElseThrow(() -> new RuntimeException("Developer not found with id: " + id));
//
//        // 2. Naye helper constructor ka istemaal karke DTO banayein
//        DeveloperProfileDto profileDto = new DeveloperProfileDto(developer);
//
//        // 3. --- FETCH COMPLETED PROJECTS ---
//        // Developer ki saari applications layein
//        List<Application> apps = applicationRepository.findByDeveloperId(id);
//        
//        for (Application app : apps) {
//            // Sirf ACCEPTED (Completed) projects ko profile mein add karein
//            // Note: Agar aapne 'COMPLETED' status add kiya hai to use check karein
//            if (app.getStatus() == Application.ApplicationStatus.ACCEPTED) {
//                profileDto.addCompletedProject(app);
//            }
//        }
//        // --------------------------------
//
//        // 4. DTO ko return karein
//        return ResponseEntity.ok(profileDto);
//    }
//}

package com.project.marketplace.controller;

import com.project.marketplace.dto.response.DeveloperProfileDto;
import com.project.marketplace.entity.Application;
import com.project.marketplace.entity.Developer;
import com.project.marketplace.repository.ApplicationRepository;
import com.project.marketplace.repository.DeveloperRepository;
import com.project.marketplace.service.CertificateService; // Import
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource; // Import
import org.springframework.http.HttpHeaders; // Import
import org.springframework.http.MediaType; // Import
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.ByteArrayInputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * This Controller handles public-facing endpoints accessible without authentication (if permitted in SecurityConfig)
 * or by any authenticated user.
 */
@RestController
@RequestMapping("/api/public")
public class PublicController {

    @Autowired
    private DeveloperRepository developerRepository;

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private CertificateService certificateService;

    /**
     * GET /api/public/developer/{id}
     * Fetches the public profile for a single developer by their ID.
     * Includes verified completed projects.
     */
    @GetMapping("/developer/{id}")
    public ResponseEntity<DeveloperProfileDto> getDeveloperProfile(@PathVariable Long id) {
        
        // 1. Developer ko ID se dhoondein
        Developer developer = developerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Developer not found with id: " + id));

        // 2. Naye helper constructor ka istemaal karke DTO banayein
        DeveloperProfileDto profileDto = new DeveloperProfileDto(developer);

        // 3. --- FETCH COMPLETED PROJECTS ---
        // Developer ki saari applications layein
        List<Application> apps = applicationRepository.findByDeveloperId(id);
        
        for (Application app : apps) {
            // Sirf ACCEPTED (Completed) projects ko profile mein add karein
            if (app.getStatus() == Application.ApplicationStatus.ACCEPTED) {
                profileDto.addCompletedProject(app);
            }
        }
        // --------------------------------

        // 4. DTO ko return karein
        return ResponseEntity.ok(profileDto);
    }

    /**
     * GET /api/public/verify/certificate/{appId}
     * This is the public verification endpoint that the QR Code points to.
     * It validates the certificate and returns the PDF for viewing/downloading.
     * Accessible to anyone with the link (if permitted in SecurityConfig).
     */
    @GetMapping("/verify/certificate/{appId}")
    public ResponseEntity<?> verifyAndDownloadCertificate(@PathVariable Long appId) {
        Application app = applicationRepository.findById(appId)
                .orElseThrow(() -> new RuntimeException("Certificate not found"));

        // Basic Validation: Check if it was actually issued and verified by Admin
        if (!app.isAdminVerified()) {
             Map<String, String> error = new HashMap<>();
             error.put("error", "This certificate ID is invalid or has not been verified by Admin yet.");
             return ResponseEntity.badRequest().body(error);
        }

        // Generate PDF on the fly
        ByteArrayInputStream bis = certificateService.generateCompletionCertificate(app);

        // Return PDF to browser (inline means it opens in browser instead of downloading)
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=verified_certificate.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(new InputStreamResource(bis));
    }
}