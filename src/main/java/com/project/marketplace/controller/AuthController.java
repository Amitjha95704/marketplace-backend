//package com.project.marketplace.controller;
//
//import com.project.marketplace.dto.request.LoginRequest;
//import com.project.marketplace.dto.request.SignupDeveloperRequest;
//import com.project.marketplace.dto.request.SignupOrgRequest;
//import com.project.marketplace.dto.response.JwtResponse;
//import com.project.marketplace.dto.response.MessageResponse;
//import com.project.marketplace.entity.Developer;
//import com.project.marketplace.entity.ERole;
//import com.project.marketplace.entity.Organization;
//import com.project.marketplace.entity.User;
//import com.project.marketplace.repository.DeveloperRepository;
//import com.project.marketplace.repository.OrganizationRepository;
//import com.project.marketplace.repository.UserRepository;
//import com.project.marketplace.security.jwt.JwtUtils;
//import com.project.marketplace.security.services.UserDetailsImpl;
//import jakarta.validation.Valid;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.ResponseEntity;
//import org.springframework.security.authentication.AuthenticationManager;
//import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
//import org.springframework.security.core.Authentication;
//import org.springframework.security.core.context.SecurityContextHolder;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.web.bind.annotation.*;
//
////@CrossOrigin(origins = "*", maxAge = 3600) // Controller level par bhi add kar sakte hain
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
//    PasswordEncoder encoder;
//
//    @Autowired
//    JwtUtils jwtUtils;
//
//    @PostMapping("/signin")
//    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
//
//        Authentication authentication = authenticationManager.authenticate(
//                new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword()));
//
//        SecurityContextHolder.getContext().setAuthentication(authentication);
//        String jwt = jwtUtils.generateJwtToken(authentication);
//
//        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
//        String role = userDetails.getRole();
//
//        return ResponseEntity.ok(new JwtResponse(jwt,
//                userDetails.getId(),
//                userDetails.getUsername(),
//                role));
//    }
//
//    @PostMapping("/signup/developer")
//    public ResponseEntity<?> registerDeveloper(@Valid @RequestBody SignupDeveloperRequest signUpRequest) {
//        if (userRepository.existsByEmail(signUpRequest.getEmail())) {
//            return ResponseEntity
//                    .badRequest()
//                    .body(new MessageResponse("Error: Email is already in use!"));
//        }
//
//        // Create new user's account
//        User user = new User(signUpRequest.getEmail(),
//                encoder.encode(signUpRequest.getPassword()),
//                ERole.ROLE_DEVELOPER);
//
//        User savedUser = userRepository.save(user);
//
//        // Create new developer profile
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
//            return ResponseEntity
//                    .badRequest()
//                    .body(new MessageResponse("Error: Email is already in use!"));
//        }
//
//        // Create new user's account
//        User user = new User(signUpRequest.getEmail(),
//                encoder.encode(signUpRequest.getPassword()),
//                ERole.ROLE_ORGANIZATION);
//
//        User savedUser = userRepository.save(user);
//
//        // Create new organization profile
//        Organization organization = new Organization(
//                signUpRequest.getCompanyName(),
//                signUpRequest.getWebsite(),
//                savedUser);
//        
//        organizationRepository.save(organization);
//
//        return ResponseEntity.ok(new MessageResponse("Organization registered successfully!"));
//    }
//}

package com.project.marketplace.controller;

import com.project.marketplace.dto.request.*; // (Updated import)
import com.project.marketplace.dto.response.JwtResponse;
import com.project.marketplace.dto.response.MessageResponse;
import com.project.marketplace.entity.*;
import com.project.marketplace.repository.*;
import com.project.marketplace.security.jwt.JwtUtils;
import com.project.marketplace.security.services.UserDetailsImpl;
import com.project.marketplace.service.EmailService; // (Import EmailService)
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException; // (Import BadCredentialsException)
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.Instant; // (Import Instant)
import java.time.temporal.ChronoUnit; // (Import ChronoUnit)
import java.util.Optional; // (Import Optional)
import java.util.UUID; // (Import UUID)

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
    EmailService emailService; // (Autowired EmailService)

    @Autowired
    PasswordEncoder encoder;

    @Autowired
    JwtUtils jwtUtils;

    @PostMapping("/signin")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {

        // --- FRIENDLY ERROR MESSAGE FIX ---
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
            // Yahaan hum 401 Unauthorized ke saath ek friendly JSON message bhej rahe hain
            return ResponseEntity.status(401).body(new MessageResponse("Error: Invalid email or password!"));
        }
        // --- END FIX ---
    }

    @PostMapping("/signup/developer")
    public ResponseEntity<?> registerDeveloper(@Valid @RequestBody SignupDeveloperRequest signUpRequest) {
        if (userRepository.existsByEmail(signUpRequest.getEmail())) {
            return ResponseEntity
                    .badRequest()
                    .body(new MessageResponse("Error: Email is already in use!"));
        }

        // Create new user's account
        User user = new User(signUpRequest.getEmail(),
                encoder.encode(signUpRequest.getPassword()),
                ERole.ROLE_DEVELOPER);

        User savedUser = userRepository.save(user);

        // Create new developer profile
        Developer developer = new Developer(
                signUpRequest.getFullName(),
                signUpRequest.getSkills(),
                savedUser);

        developerRepository.save(developer);

        return ResponseEntity.ok(new MessageResponse("Developer registered successfully!"));
    }

    @PostMapping("/signup/organization")
    public ResponseEntity<?> registerOrganization(@Valid @RequestBody SignupOrgRequest signUpRequest) {
        if (userRepository.existsByEmail(signUpRequest.getEmail())) {
            return ResponseEntity
                    .badRequest()
                    .body(new MessageResponse("Error: Email is already in use!"));
        }

        // Create new user's account
        User user = new User(signUpRequest.getEmail(),
                encoder.encode(signUpRequest.getPassword()),
                ERole.ROLE_ORGANIZATION);

        User savedUser = userRepository.save(user);

        // Create new organization profile
        Organization organization = new Organization(
                signUpRequest.getCompanyName(),
                signUpRequest.getWebsite(),
                savedUser);
        
        organizationRepository.save(organization);

        return ResponseEntity.ok(new MessageResponse("Organization registered successfully!"));
    }

    // --- FORGOT PASSWORD ENDPOINT ---
    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@Valid @RequestBody ForgotPasswordRequest forgotPasswordRequest) {
        Optional<User> userOptional = userRepository.findByEmail(forgotPasswordRequest.getEmail());

        if (userOptional.isPresent()) {
            User user = userOptional.get();
            
            // Token generate karein
            String token = UUID.randomUUID().toString();
            user.setResetPasswordToken(token);
            // Token ko 1 ghante ke liye valid rakhein
            user.setResetPasswordTokenExpiry(Instant.now().plus(1, ChronoUnit.HOURS)); 
            
            userRepository.save(user);

            // Reset link email karein
            // Note: Frontend URL (localhost:5173) ko yahaan hardcode kiya gaya hai
            String resetLink = "http://localhost:5173/reset-password?token=" + token;
            String subject = "Your Password Reset Link for ProjectHub";
            String text = "Hi,\n\n"
                        + "You requested to reset your password. Click the link below to set a new password:\n"
                        + resetLink + "\n\n"
                        + "This link will expire in 1 hour.\n\n"
                        + "If you did not request this, please ignore this email.";
            
            emailService.sendSimpleMessage(user.getEmail(), subject, text);
        }

        // Hamesha success message bhejien, taaki koi guess na kar paaye ki email exist karta hai ya nahi
        return ResponseEntity.ok(new MessageResponse("If an account with that email exists, a password reset link has been sent."));
    }

    // --- RESET PASSWORD ENDPOINT ---
    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@Valid @RequestBody ResetPasswordRequest resetPasswordRequest) {
        
        Optional<User> userOptional = userRepository.findByResetPasswordToken(resetPasswordRequest.getToken());

        if (userOptional.isEmpty()) {
            return ResponseEntity.badRequest().body(new MessageResponse("Error: Invalid password reset token."));
        }

        User user = userOptional.get();

        // Check karein ki token expire toh nahi ho gaya
        if (user.getResetPasswordTokenExpiry().isBefore(Instant.now())) {
            user.setResetPasswordToken(null);
            user.setResetPasswordTokenExpiry(null);
            userRepository.save(user);
            return ResponseEntity.badRequest().body(new MessageResponse("Error: Password reset token has expired."));
        }

        // Sab theek hai, password update karein
        user.setPassword(encoder.encode(resetPasswordRequest.getPassword()));
        
        // Token ko clear karein taaki dobara use na ho sake
        user.setResetPasswordToken(null);
        user.setResetPasswordTokenExpiry(null);

        userRepository.save(user);

        return ResponseEntity.ok(new MessageResponse("Password has been reset successfully. You can now login."));
    }
}
