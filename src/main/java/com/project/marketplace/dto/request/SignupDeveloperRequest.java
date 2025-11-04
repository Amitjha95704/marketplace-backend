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
}