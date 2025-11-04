package com.project.marketplace.controller;

import com.project.marketplace.dto.response.DeveloperProfileDto;
import com.project.marketplace.entity.Developer;
import com.project.marketplace.repository.DeveloperRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Yeh Controller public-facing data (jaise developer profiles) ke liye hai
 * jise koi bhi logged-in user (jaise ek Organization) dekh sakta hai.
 */
@RestController
@RequestMapping("/api/public")
public class PublicController {

    @Autowired
    private DeveloperRepository developerRepository;

    @GetMapping("/developer/{id}")
    public ResponseEntity<DeveloperProfileDto> getDeveloperProfile(@PathVariable Long id) {
        
        // 1. Developer ko database se fetch karein
        Developer developer = developerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Developer not found with id: " + id));

        // 2. Naye helper constructor ka istemaal karke DTO banayein
        // Yeh line 'DeveloperProfileDto' (jo Canvas mein hai) ke code se match karti hai
        DeveloperProfileDto profileDto = new DeveloperProfileDto(developer);

        // 3. DTO ko return karein
        return ResponseEntity.ok(profileDto);
    }
}