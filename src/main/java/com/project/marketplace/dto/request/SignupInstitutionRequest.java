package com.project.marketplace.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class SignupInstitutionRequest {
    @NotBlank
    @Email
    private String email;

    @NotBlank
    @Size(min = 6, max = 40)
    private String password;

    @NotBlank
    private String institutionName;

    @NotBlank
    private String website;

    @NotBlank
    private String accessCode; // College khud set karega signup ke time
}