package com.project.marketplace.dto.response;

import com.project.marketplace.entity.Developer;
import com.project.marketplace.entity.User;
import lombok.Data;

/**
 * This DTO holds the public-facing information for a developer.
 * It combines data from the Developer entity and the User entity.
 */
@Data
public class DeveloperProfileDto {

    private Long id;
    private String fullName;
    private String skills;
    private String email;

    // Helper constructor to easily create this DTO
    public DeveloperProfileDto(Developer developer) {
        this.id = developer.getId();
        this.fullName = developer.getFullName();
        this.skills = developer.getSkills();
        
        // Get the email from the associated User object
        if (developer.getUser() != null) {
            this.email = developer.getUser().getEmail();
        } else {
            this.email = "Contact info not available";
        }
    }
}
