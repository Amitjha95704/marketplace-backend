package com.project.marketplace.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * DTO (Data Transfer Object) to carry data from the frontend
 * when a Developer updates their profile.
 */
@Data
public class DeveloperProfileUpdateDto {
    
    @NotBlank(message = "Full name cannot be blank")
    private String fullName;

    @NotBlank(message = "Skills cannot be blank")
    private String skills;
    private String description;
    
    private String portfolioUrl;
    private String githubUrl;
    private String linkedinUrl;
    private String experienceLevel;
}

