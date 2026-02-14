//
//////
//////package com.project.marketplace.controller;
//////
//////import com.project.marketplace.dto.request.*;
//////import com.project.marketplace.dto.response.JwtResponse;
//////import com.project.marketplace.dto.response.MessageResponse;
//////import com.project.marketplace.entity.*;
//////import com.project.marketplace.repository.*;
//////import com.project.marketplace.security.jwt.JwtUtils;
//////import com.project.marketplace.security.services.UserDetailsImpl;
//////import com.project.marketplace.service.EmailService;
//////import jakarta.validation.Valid;
//////import org.springframework.beans.factory.annotation.Autowired;
//////import org.springframework.http.ResponseEntity;
//////import org.springframework.security.authentication.AuthenticationManager;
//////import org.springframework.security.authentication.BadCredentialsException;
//////import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
//////import org.springframework.security.core.Authentication;
//////import org.springframework.security.core.context.SecurityContextHolder;
//////import org.springframework.security.crypto.password.PasswordEncoder;
//////import org.springframework.web.bind.annotation.*;
//////
//////import java.time.Instant;
//////import java.time.temporal.ChronoUnit;
//////import java.util.Optional;
//////import java.util.UUID;
//////
//////@RestController
//////@RequestMapping("/api/auth")
//////public class AuthController {
//////    @Autowired
//////    AuthenticationManager authenticationManager;
//////
//////    @Autowired
//////    UserRepository userRepository;
//////
//////    @Autowired
//////    DeveloperRepository developerRepository;
//////
//////    @Autowired
//////    OrganizationRepository organizationRepository;
//////
//////    @Autowired
//////    InstitutionRepository institutionRepository; 
//////
//////    @Autowired
//////    EmailService emailService;
//////
//////    @Autowired
//////    PasswordEncoder encoder;
//////
//////    @Autowired
//////    JwtUtils jwtUtils;
//////
//////    @PostMapping("/signin")
//////    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
//////        try {
//////            Authentication authentication = authenticationManager.authenticate(
//////                    new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword()));
//////
//////            SecurityContextHolder.getContext().setAuthentication(authentication);
//////            String jwt = jwtUtils.generateJwtToken(authentication);
//////
//////            UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
//////            String role = userDetails.getRole();
//////
//////            return ResponseEntity.ok(new JwtResponse(jwt,
//////                    userDetails.getId(),
//////                    userDetails.getUsername(),
//////                    role));
//////        } catch (BadCredentialsException e) {
//////            return ResponseEntity.status(401).body(new MessageResponse("Error: Invalid email or password!"));
//////        }
//////    }
//////
//////    // --- DEVELOPER SIGNUP (Yahan Logic Hai) ---
//////    @PostMapping("/signup/developer")
//////    public ResponseEntity<?> registerDeveloper(@Valid @RequestBody SignupDeveloperRequest signUpRequest) {
//////        if (userRepository.existsByEmail(signUpRequest.getEmail())) {
//////            return ResponseEntity.badRequest().body(new MessageResponse("Error: Email is already in use!"));
//////        }
//////
//////        User user = new User(signUpRequest.getEmail(),
//////                encoder.encode(signUpRequest.getPassword()),
//////                ERole.ROLE_DEVELOPER);
//////
//////        // --- MAIN LOGIC: Agar Access Code hai, to Link karo ---
//////        if (signUpRequest.getInstitutionCode() != null && !signUpRequest.getInstitutionCode().isEmpty()) {
//////            Optional<Institution> collegeOpt = institutionRepository.findByAccessCode(signUpRequest.getInstitutionCode());
//////            if (collegeOpt.isPresent()) {
//////                user.setInstitution(collegeOpt.get());
//////                // Default status PENDING rakhenge taaki Institute approve kar sake
//////                user.setInstitutionStatus(VerificationStatus.PENDING);
//////            } else {
//////                return ResponseEntity.badRequest().body(new MessageResponse("Error: Invalid College Access Code!"));
//////            }
//////        }
//////        // -----------------------------------------------------
//////
//////        User savedUser = userRepository.save(user);
//////
//////        Developer developer = new Developer(
//////                signUpRequest.getFullName(),
//////                signUpRequest.getSkills(),
//////                savedUser);
//////
//////        developerRepository.save(developer);
//////
//////        return ResponseEntity.ok(new MessageResponse("Developer registered successfully!"));
//////    }
//////
//////    // --- Organization Signup ---
//////    @PostMapping("/signup/organization")
//////    public ResponseEntity<?> registerOrganization(@Valid @RequestBody SignupOrgRequest signUpRequest) {
//////        if (userRepository.existsByEmail(signUpRequest.getEmail())) {
//////            return ResponseEntity.badRequest().body(new MessageResponse("Error: Email is already in use!"));
//////        }
//////        User user = new User(signUpRequest.getEmail(),
//////                encoder.encode(signUpRequest.getPassword()),
//////                ERole.ROLE_ORGANIZATION);
//////        User savedUser = userRepository.save(user);
//////        Organization organization = new Organization(
//////                signUpRequest.getCompanyName(),
//////                signUpRequest.getWebsite(),
//////                "Company description not set.", 
//////                savedUser);
//////        organizationRepository.save(organization);
//////        return ResponseEntity.ok(new MessageResponse("Organization registered successfully!"));
//////    }
//////
//////    // --- Institution Signup ---
//////    @PostMapping("/signup/institution")
//////    public ResponseEntity<?> registerInstitution(@Valid @RequestBody SignupInstitutionRequest signUpRequest) {
//////        if (userRepository.existsByEmail(signUpRequest.getEmail())) {
//////            return ResponseEntity.badRequest().body(new MessageResponse("Error: Email is already in use!"));
//////        }
//////        if (institutionRepository.findByAccessCode(signUpRequest.getAccessCode()).isPresent()) {
//////             return ResponseEntity.badRequest().body(new MessageResponse("Error: Access Code already taken!"));
//////        }
//////        User user = new User(signUpRequest.getEmail(),
//////                encoder.encode(signUpRequest.getPassword()),
//////                ERole.ROLE_INSTITUTION);
//////        User savedUser = userRepository.save(user);
//////        Institution institution = new Institution(
//////                signUpRequest.getInstitutionName(),
//////                signUpRequest.getWebsite(),
//////                signUpRequest.getAccessCode(),
//////                savedUser);
//////        institutionRepository.save(institution);
//////        return ResponseEntity.ok(new MessageResponse("Institution registered successfully!"));
//////    }
//////    
//////    @PostMapping("/forgot-password")
//////    public ResponseEntity<?> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
//////        // Shortened for brevity
//////        return ResponseEntity.ok(new MessageResponse("Reset link logic placeholder"));
//////    }
//////    
//////    @PostMapping("/reset-password")
//////    public ResponseEntity<?> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
//////        // Shortened for brevity
//////         return ResponseEntity.ok(new MessageResponse("Reset password logic placeholder"));
//////    }
//////}
//
//
//package com.project.marketplace.controller;
//
//import com.project.marketplace.dto.request.*;
//import com.project.marketplace.dto.response.JwtResponse;
//import com.project.marketplace.dto.response.MessageResponse;
//import com.project.marketplace.entity.*;
//import com.project.marketplace.repository.*;
//import com.project.marketplace.security.jwt.JwtUtils;
//import com.project.marketplace.security.services.UserDetailsImpl;
//import com.project.marketplace.service.EmailService;
//import jakarta.validation.Valid;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.ResponseEntity;
//import org.springframework.security.authentication.AuthenticationManager;
//import org.springframework.security.authentication.BadCredentialsException;
//import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
//import org.springframework.security.core.Authentication;
//import org.springframework.security.core.context.SecurityContextHolder;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.web.bind.annotation.*;
//
//import java.time.Instant;
//import java.time.temporal.ChronoUnit;
//import java.util.Optional;
//import java.util.UUID;
//
//@RestController
//@RequestMapping("/api/auth")
//public class AuthController {
//    @Autowired
//    AuthenticationManager authenticationManager;
//
//    @Autowired
//    UserRepository userRepository;
//
//    @Autowired
//    DeveloperRepository developerRepository;
//
//    @Autowired
//    OrganizationRepository organizationRepository;
//
//    @Autowired
//    InstitutionRepository institutionRepository; 
//
//    @Autowired
//    EmailService emailService;
//
//    @Autowired
//    PasswordEncoder encoder;
//
//    @Autowired
//    JwtUtils jwtUtils;
//
//    @PostMapping("/signin")
//    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
//        try {
//            Authentication authentication = authenticationManager.authenticate(
//                    new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword()));
//
//            SecurityContextHolder.getContext().setAuthentication(authentication);
//            String jwt = jwtUtils.generateJwtToken(authentication);
//
//            UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
//            String role = userDetails.getRole();
//
//            return ResponseEntity.ok(new JwtResponse(jwt,
//                    userDetails.getId(),
//                    userDetails.getUsername(),
//                    role));
//        } catch (BadCredentialsException e) {
//            return ResponseEntity.status(401).body(new MessageResponse("Error: Invalid email or password!"));
//        }
//    }
//
//    // --- DEVELOPER SIGNUP UPDATE ---
//    @PostMapping("/signup/developer")
//    public ResponseEntity<?> registerDeveloper(@Valid @RequestBody SignupDeveloperRequest signUpRequest) {
//        if (userRepository.existsByEmail(signUpRequest.getEmail())) {
//            return ResponseEntity.badRequest().body(new MessageResponse("Error: Email is already in use!"));
//        }
//
//        User user = new User(signUpRequest.getEmail(),
//                encoder.encode(signUpRequest.getPassword()),
//                ERole.ROLE_DEVELOPER);
//
//        // --- DIRECT ACCESS CODE SAVING LOGIC ---
//        if (signUpRequest.getInstitutionCode() != null && !signUpRequest.getInstitutionCode().isEmpty()) {
//            // Hum code check nahi karenge ki exist karta hai ya nahi, bas save kar denge.
//            // Matching hum baad mein Institution Panel pe karenge.
//            user.setEnteredAccessCode(signUpRequest.getInstitutionCode());
//            user.setInstitutionStatus(VerificationStatus.PENDING);
//            
//            // Optional: Agar abhi bhi link karna hai future ke liye (database relation ke liye)
//            Optional<Institution> collegeOpt = institutionRepository.findByAccessCode(signUpRequest.getInstitutionCode());
//            if (collegeOpt.isPresent()) {
//                user.setInstitution(collegeOpt.get());
//            }
//        }
//        // --------------------------------
//
//        User savedUser = userRepository.save(user);
//
//        Developer developer = new Developer(
//                signUpRequest.getFullName(),
//                signUpRequest.getSkills(),
//                savedUser);
//
//        developerRepository.save(developer);
//
//        return ResponseEntity.ok(new MessageResponse("Developer registered successfully!"));
//    }
//
//    @PostMapping("/signup/organization")
//    public ResponseEntity<?> registerOrganization(@Valid @RequestBody SignupOrgRequest signUpRequest) {
//        if (userRepository.existsByEmail(signUpRequest.getEmail())) {
//            return ResponseEntity.badRequest().body(new MessageResponse("Error: Email is already in use!"));
//        }
//
//        User user = new User(signUpRequest.getEmail(),
//                encoder.encode(signUpRequest.getPassword()),
//                ERole.ROLE_ORGANIZATION);
//
//        User savedUser = userRepository.save(user);
//
//        Organization organization = new Organization(
//                signUpRequest.getCompanyName(),
//                signUpRequest.getWebsite(),
//                "Company description not set.", 
//                savedUser);
//        
//        organizationRepository.save(organization);
//
//        return ResponseEntity.ok(new MessageResponse("Organization registered successfully!"));
//    }
//
//    @PostMapping("/signup/institution")
//    public ResponseEntity<?> registerInstitution(@Valid @RequestBody SignupInstitutionRequest signUpRequest) {
//        if (userRepository.existsByEmail(signUpRequest.getEmail())) {
//            return ResponseEntity.badRequest().body(new MessageResponse("Error: Email is already in use!"));
//        }
//        
//        if (institutionRepository.findByAccessCode(signUpRequest.getAccessCode()).isPresent()) {
//             return ResponseEntity.badRequest().body(new MessageResponse("Error: Access Code already taken! Please choose another."));
//        }
//
//        User user = new User(signUpRequest.getEmail(),
//                encoder.encode(signUpRequest.getPassword()),
//                ERole.ROLE_INSTITUTION);
//
//        User savedUser = userRepository.save(user);
//
//        Institution institution = new Institution(
//                signUpRequest.getInstitutionName(),
//                signUpRequest.getWebsite(),
//                signUpRequest.getAccessCode(),
//                savedUser);
//        
//        institutionRepository.save(institution);
//
//        return ResponseEntity.ok(new MessageResponse("Institution registered successfully!"));
//    }
//
//    @PostMapping("/forgot-password")
//    public ResponseEntity<?> forgotPassword(@Valid @RequestBody ForgotPasswordRequest forgotPasswordRequest) {
//        Optional<User> userOptional = userRepository.findByEmail(forgotPasswordRequest.getEmail());
//
//        if (userOptional.isPresent()) {
//            User user = userOptional.get();
//            
//            String token = UUID.randomUUID().toString();
//            user.setResetPasswordToken(token);
//            user.setResetPasswordTokenExpiry(Instant.now().plus(1, ChronoUnit.HOURS)); 
//            
//            userRepository.save(user);
//
//            String resetLink = "http://localhost:5173/reset-password?token=" + token;
//            String subject = "Your Password Reset Link for ProjectHub";
//            String text = "Hi,\n\n"
//                        + "You requested to reset your password. Click the link below to set a new password:\n"
//                        + resetLink + "\n\n"
//                        + "This link will expire in 1 hour.\n\n"
//                        + "If you did not request this, please ignore this email.";
//            
//            emailService.sendSimpleMessage(user.getEmail(), subject, text);
//        }
//
//        return ResponseEntity.ok(new MessageResponse("If an account with that email exists, a password reset link has been sent."));
//    }
//
//    @PostMapping("/reset-password")
//    public ResponseEntity<?> resetPassword(@Valid @RequestBody ResetPasswordRequest resetPasswordRequest) {
//        
//        Optional<User> userOptional = userRepository.findByResetPasswordToken(resetPasswordRequest.getToken());
//
//        if (userOptional.isEmpty()) {
//            return ResponseEntity.badRequest().body(new MessageResponse("Error: Invalid password reset token."));
//        }
//
//        User user = userOptional.get();
//
//        if (user.getResetPasswordTokenExpiry().isBefore(Instant.now())) {
//            user.setResetPasswordToken(null);
//            user.setResetPasswordTokenExpiry(null);
//            userRepository.save(user);
//            return ResponseEntity.badRequest().body(new MessageResponse("Error: Password reset token has expired."));
//        }
//
//        user.setPassword(encoder.encode(resetPasswordRequest.getPassword())); 
//        
//        user.setResetPasswordToken(null);
//        user.setResetPasswordTokenExpiry(null);
//
//        userRepository.save(user);
//
//        return ResponseEntity.ok(new MessageResponse("Password has been reset successfully. You can now login."));
//    }
//}

package com.project.marketplace.controller;

import com.project.marketplace.dto.request.*;
import com.project.marketplace.dto.response.JwtResponse;
import com.project.marketplace.dto.response.MessageResponse;
import com.project.marketplace.entity.*;
import com.project.marketplace.repository.*;
import com.project.marketplace.security.jwt.JwtUtils;
import com.project.marketplace.security.services.UserDetailsImpl;
import com.project.marketplace.service.EmailService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    @Autowired
    AuthenticationManager authenticationManager;

    @Autowired
    UserRepository userRepository;

    @Autowired
    DeveloperRepository developerRepository;

    @Autowired
    OrganizationRepository organizationRepository;

    @Autowired
    InstitutionRepository institutionRepository; 

    @Autowired
    EmailService emailService;

    @Autowired
    PasswordEncoder encoder;

    @Autowired
    JwtUtils jwtUtils;

    // --- LOGIN ---
    @PostMapping("/signin")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword()));

            SecurityContextHolder.getContext().setAuthentication(authentication);
            String jwt = jwtUtils.generateJwtToken(authentication);

            UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
            String role = userDetails.getRole();

            return ResponseEntity.ok(new JwtResponse(jwt,
                    userDetails.getId(),
                    userDetails.getUsername(),
                    role));
        } catch (BadCredentialsException e) {
            return ResponseEntity.status(401).body(new MessageResponse("Error: Invalid email or password!"));
        }
    }

    // --- DEVELOPER SIGNUP ---
    @PostMapping("/signup/developer")
    public ResponseEntity<?> registerDeveloper(@Valid @RequestBody SignupDeveloperRequest signUpRequest) {
        if (userRepository.existsByEmail(signUpRequest.getEmail())) {
            return ResponseEntity.badRequest().body(new MessageResponse("Error: Email is already in use!"));
        }

        // Create new user's account
        User user = new User(signUpRequest.getEmail(),
                encoder.encode(signUpRequest.getPassword()),
                ERole.ROLE_DEVELOPER);

        // --- DIRECT ACCESS CODE SAVING LOGIC ---
        if (signUpRequest.getInstitutionCode() != null && !signUpRequest.getInstitutionCode().isEmpty()) {
            // Hum code check nahi karenge ki exist karta hai ya nahi, bas save kar denge.
            // Matching hum baad mein Institution Panel pe karenge.
            user.setEnteredAccessCode(signUpRequest.getInstitutionCode());
            user.setInstitutionStatus(VerificationStatus.PENDING);
            
            // Optional: Agar abhi bhi link karna hai future ke liye (database relation ke liye)
            Optional<Institution> collegeOpt = institutionRepository.findByAccessCode(signUpRequest.getInstitutionCode());
            if (collegeOpt.isPresent()) {
                user.setInstitution(collegeOpt.get());
            }
        }
        // --------------------------------

        User savedUser = userRepository.save(user);

        // Create new developer profile
        Developer developer = new Developer(
                signUpRequest.getFullName(),
                signUpRequest.getSkills(),
                savedUser);

        // --- SAVE ACADEMIC INFO ---
        // Agar institution code diya gaya hai toh academic details bhi save karein
        if (signUpRequest.getInstitutionCode() != null && !signUpRequest.getInstitutionCode().isEmpty()) {
            developer.setAcademicCollege(signUpRequest.getAcademicCollege());
            developer.setAcademicRollNo(signUpRequest.getAcademicRollNo());
            developer.setAcademicBranch(signUpRequest.getAcademicBranch());
            developer.setAcademicCourse(signUpRequest.getAcademicCourse());
            developer.setAcademicYear(signUpRequest.getAcademicYear());
        }
        // --------------------------

        developerRepository.save(developer);

        return ResponseEntity.ok(new MessageResponse("Developer registered successfully!"));
    }

    // --- ORGANIZATION SIGNUP ---
    @PostMapping("/signup/organization")
    public ResponseEntity<?> registerOrganization(@Valid @RequestBody SignupOrgRequest signUpRequest) {
        if (userRepository.existsByEmail(signUpRequest.getEmail())) {
            return ResponseEntity.badRequest().body(new MessageResponse("Error: Email is already in use!"));
        }

        User user = new User(signUpRequest.getEmail(),
                encoder.encode(signUpRequest.getPassword()),
                ERole.ROLE_ORGANIZATION);

        User savedUser = userRepository.save(user);

        Organization organization = new Organization(
                signUpRequest.getCompanyName(),
                signUpRequest.getWebsite(),
                "Company description not set.", 
                savedUser);
        
        organizationRepository.save(organization);

        return ResponseEntity.ok(new MessageResponse("Organization registered successfully!"));
    }

    // --- INSTITUTION SIGNUP ---
    @PostMapping("/signup/institution")
    public ResponseEntity<?> registerInstitution(@Valid @RequestBody SignupInstitutionRequest signUpRequest) {
        if (userRepository.existsByEmail(signUpRequest.getEmail())) {
            return ResponseEntity.badRequest().body(new MessageResponse("Error: Email is already in use!"));
        }
        
        // Check if access code is unique
        if (institutionRepository.findByAccessCode(signUpRequest.getAccessCode()).isPresent()) {
             return ResponseEntity.badRequest().body(new MessageResponse("Error: Access Code already taken! Please choose another."));
        }

        User user = new User(signUpRequest.getEmail(),
                encoder.encode(signUpRequest.getPassword()),
                ERole.ROLE_INSTITUTION);

        User savedUser = userRepository.save(user);

        Institution institution = new Institution(
                signUpRequest.getInstitutionName(),
                signUpRequest.getWebsite(),
                signUpRequest.getAccessCode(),
                savedUser);
        
        institutionRepository.save(institution);

        return ResponseEntity.ok(new MessageResponse("Institution registered successfully!"));
    }

    // --- FORGOT PASSWORD ---
    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@Valid @RequestBody ForgotPasswordRequest forgotPasswordRequest) {
        Optional<User> userOptional = userRepository.findByEmail(forgotPasswordRequest.getEmail());

        if (userOptional.isPresent()) {
            User user = userOptional.get();
            
            String token = UUID.randomUUID().toString();
            user.setResetPasswordToken(token);
            user.setResetPasswordTokenExpiry(Instant.now().plus(1, ChronoUnit.HOURS)); 
            
            userRepository.save(user);

            // Note: Change URL for production
            String resetLink = "http://localhost:5173/reset-password?token=" + token;
            String subject = "Your Password Reset Link for ProjectHub";
            String text = "Hi,\n\n"
                        + "You requested to reset your password. Click the link below to set a new password:\n"
                        + resetLink + "\n\n"
                        + "This link will expire in 1 hour.\n\n"
                        + "If you did not request this, please ignore this email.";
            
            emailService.sendSimpleMessage(user.getEmail(), subject, text);
        }

        return ResponseEntity.ok(new MessageResponse("If an account with that email exists, a password reset link has been sent."));
    }

    // --- RESET PASSWORD ---
    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@Valid @RequestBody ResetPasswordRequest resetPasswordRequest) {
        
        Optional<User> userOptional = userRepository.findByResetPasswordToken(resetPasswordRequest.getToken());

        if (userOptional.isEmpty()) {
            return ResponseEntity.badRequest().body(new MessageResponse("Error: Invalid password reset token."));
        }

        User user = userOptional.get();

        if (user.getResetPasswordTokenExpiry().isBefore(Instant.now())) {
            user.setResetPasswordToken(null);
            user.setResetPasswordTokenExpiry(null);
            userRepository.save(user);
            return ResponseEntity.badRequest().body(new MessageResponse("Error: Password reset token has expired."));
        }

        user.setPassword(encoder.encode(resetPasswordRequest.getPassword())); 
        
        user.setResetPasswordToken(null);
        user.setResetPasswordTokenExpiry(null);

        userRepository.save(user);

        return ResponseEntity.ok(new MessageResponse("Password has been reset successfully. You can now login."));
    }
}
