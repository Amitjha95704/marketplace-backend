package com.project.marketplace.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * DTO (Data Transfer Object) to carry data from the frontend
 * when an Organization updates their profile.
 */
@Data
public class OrgProfileUpdateDto {
    
    @NotBlank(message = "Company name cannot be blank")
    private String companyName;

    // Website optional ho sakti hai, isliye @NotBlank nahi hai
    private String website;
}

