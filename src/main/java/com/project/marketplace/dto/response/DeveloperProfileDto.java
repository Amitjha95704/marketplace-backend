////package com.project.marketplace.dto.response;
////
////import com.project.marketplace.entity.Developer;
////import com.project.marketplace.entity.User;
////import lombok.Data;
////
/////**
//// * This DTO holds the public-facing information for a developer.
//// * It combines data from the Developer entity and the User entity.
//// */
////@Data
////public class DeveloperProfileDto {
////
////    private Long id;
////    private String fullName;
////    private String skills;
////    private String email;
////
////    // Helper constructor to easily create this DTO
////    public DeveloperProfileDto(Developer developer) {
////        this.id = developer.getId();
////        this.fullName = developer.getFullName();
////        this.skills = developer.getSkills();
////        
////        // Get the email from the associated User object
////        if (developer.getUser() != null) {
////            this.email = developer.getUser().getEmail();
////        } else {
////            this.email = "Contact info not available";
////        }
////    }
////}
//
//package com.project.marketplace.dto.response;
//
//import com.project.marketplace.entity.Developer;
//import lombok.Data;
//
//@Data
//public class DeveloperProfileDto {
//
//    private Long id;
//    private String fullName;
//    private String skills;
//    private String email;
//    
//    // --- NEW FIELDS ---
//    private String description;
//    private String portfolioUrl;
//    private String githubUrl;
//    private String linkedinUrl;
//    private String experienceLevel;
//    // --- END ---
//    
//    // --- ACADEMIC FIELDS ---
//    private String academicCollege;
//    private String academicRollNo;
//    private String academicBranch;
//    private String academicCourse;
//    private String academicYear;
//    // -----------------------
//
//    // --- NEW: Verified Projects List ---
//   
//
//
//    public DeveloperProfileDto(Developer developer) {
//        this.id = developer.getId();
//        this.fullName = developer.getFullName();
//        this.skills = developer.getSkills();
//        this.description = developer.getDescription();
//        this.portfolioUrl = developer.getPortfolioUrl();
//        this.githubUrl = developer.getGithubUrl();
//        this.linkedinUrl = developer.getLinkedinUrl();
//        this.experienceLevel = developer.getExperienceLevel();
//        
//        
//        // Map Academic Fields
//        this.academicCollege = developer.getAcademicCollege();
//        this.academicRollNo = developer.getAcademicRollNo();
//        this.academicBranch = developer.getAcademicBranch();
//        this.academicCourse = developer.getAcademicCourse();
//        this.academicYear = developer.getAcademicYear();
//        
//        
//        if (developer.getUser() != null) {
//            this.email = developer.getUser().getEmail();
//        } else {
//            this.email = "Contact info not available";
//        }
//        
//        
//    }
//}

package com.project.marketplace.dto.response;

import com.project.marketplace.entity.Application;
import com.project.marketplace.entity.Developer;
import lombok.Data;
import java.util.ArrayList;
import java.util.List;

@Data
public class DeveloperProfileDto {

    private Long id;
    private String fullName;
    private String skills;
    private String email;
    
    private String description;
    private String portfolioUrl;
    private String githubUrl;
    private String linkedinUrl;
    private String experienceLevel;

    private String academicCollege;
    private String academicRollNo;
    private String academicBranch;
    private String academicCourse;
    private String academicYear;

    // --- NEW: Verified Projects List ---
    private List<CompletedProjectDto> completedProjects = new ArrayList<>();

    public DeveloperProfileDto(Developer developer) {
        this.id = developer.getId();
        this.fullName = developer.getFullName();
        this.skills = developer.getSkills();
        this.description = developer.getDescription();
        this.portfolioUrl = developer.getPortfolioUrl();
        this.githubUrl = developer.getGithubUrl();
        this.linkedinUrl = developer.getLinkedinUrl();
        this.experienceLevel = developer.getExperienceLevel();

        this.academicCollege = developer.getAcademicCollege();
        this.academicRollNo = developer.getAcademicRollNo();
        this.academicBranch = developer.getAcademicBranch();
        this.academicCourse = developer.getAcademicCourse();
        this.academicYear = developer.getAcademicYear();
        
        if (developer.getUser() != null) {
            this.email = developer.getUser().getEmail();
        } else {
            this.email = "Contact info not available";
        }
    }

    // --- Helper Method to add projects ---
    public void addCompletedProject(Application app) {
        this.completedProjects.add(new CompletedProjectDto(
            app.getProject().getTitle(),
            app.getProject().getOrganization().getCompanyName(),
            "Completed" // Or use date
        ));
    }

    // --- Small Inner DTO for Project Details ---
    @Data
    public static class CompletedProjectDto {
        private String title;
        private String organizationName;
        private String status;

        public CompletedProjectDto(String title, String organizationName, String status) {
            this.title = title;
            this.organizationName = organizationName;
            this.status = status;
        }
    }
}