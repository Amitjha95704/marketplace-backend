package com.project.marketplace.dto.response;

import com.project.marketplace.entity.Project;
import lombok.Data;

/**
 * Yeh DTO ek Project aur AI dwaara diya gaya "reason" hold karta hai,
 * taaki frontend par dikha sakein ki yeh project kyun recommend kiya gaya.
 */
@Data
public class RecommendedProjectDto {

    private Project project;
    private String reason; // e.g., "Matches your 'React' and 'Spring Boot' skills"

    public RecommendedProjectDto(Project project, String reason) {
        this.project = project;
        this.reason = reason;
    }
}

