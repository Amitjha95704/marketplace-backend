//////package com.project.marketplace.entity;
//////
//////import jakarta.persistence.*;
//////import jakarta.validation.constraints.Email;
//////import jakarta.validation.constraints.NotBlank;
//////import jakarta.validation.constraints.Size;
//////import lombok.Data;
//////import lombok.NoArgsConstructor;
//////
//////@Entity
//////@Table(name = "users", 
//////    uniqueConstraints = { 
//////      @UniqueConstraint(columnNames = "email") 
//////    })
//////@Data
//////@NoArgsConstructor
//////public class User {
//////    @Id
//////    @GeneratedValue(strategy = GenerationType.IDENTITY)
//////    private Long id;
//////
//////    @NotBlank
//////    @Size(max = 50)
//////    @Email
//////    private String email;
//////
//////    @NotBlank
//////    @Size(max = 120)
//////    private String password;
//////
//////    @Enumerated(EnumType.STRING)
//////    @Column(length = 20)
//////    private ERole role;
//////
//////    public User(String email, String password, ERole role) {
//////        this.email = email;
//////        this.password = password;
//////        this.role = role;
//////    }
//////}
////
package com.project.marketplace.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.Instant;

@Entity
@Table(name = "users", 
    uniqueConstraints = { 
      @UniqueConstraint(columnNames = "email") 
    })
@Data
@NoArgsConstructor
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 50)
    @Email
    private String email;

    @NotBlank
    @Size(max = 120)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private ERole role;

    // --- FORGOT PASSWORD FIELDS ---
    @Column(name = "reset_password_token")
    private String resetPasswordToken;

    @Column(name = "reset_password_token_expiry")
    private Instant resetPasswordTokenExpiry;

    private String enteredAccessCode;
    
    // --- INSTITUTIONAL LINKING ---
    // Agar user student hai aur kisi college se juda hai
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "institution_id")
    private Institution institution; 

    // --- NEW FIELD: VERIFICATION STATUS ---
    // PENDING, APPROVED, ya REJECTED status ke liye
    @Enumerated(EnumType.STRING)
    private VerificationStatus institutionStatus; 
    // --------------------------------------

    public User(String email, String password, ERole role) {
        this.email = email;
        this.password = password;
        this.role = role;
    }
}

//package com.project.marketplace.entity;
//
//import jakarta.persistence.*;
//import lombok.*;
//
//@Data
//@NoArgsConstructor
//@AllArgsConstructor
//@Entity
//@Table(name = "user")
//public class User {
//
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    private Long id;
//
//    @Column(nullable = false, unique = true)
//    private String email;
//
//    @Column(nullable = false)
//    private String password;
//
//    @Enumerated(EnumType.STRING)
//    private ERole role;
//
//    private String enteredAccessCode;
//
//    @ManyToOne
//    @JoinColumn(name = "institution_id")
//    private Institution institution;
//
//    @Enumerated(EnumType.STRING)
//    private InstitutionStatus institutionStatus = InstitutionStatus.PENDING;
//
//    // Custom constructor for signup
//    public User(String email, String password, ERole role) {
//        this.email = email;
//        this.password = password;
//        this.role = role;
//    }
//
//
//}

