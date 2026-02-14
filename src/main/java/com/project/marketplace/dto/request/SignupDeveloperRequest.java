package com.project.marketplace.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class SignupDeveloperRequest {
    @NotBlank
    @Email
    private String email;

    @NotBlank
    @Size(min = 6, max = 40)
    private String password;

    @NotBlank
    private String fullName;

    @NotBlank
    private String skills;

    private String institutionCode;
    
 // --- NEW: ACADEMIC INFO (Optional, sent only if institutionCode is provided) ---
    private String academicCollege;
    private String academicRollNo;
    private String academicBranch;
    private String academicCourse;
    private String academicYear;
		
	
    
}