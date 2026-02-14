package com.project.marketplace.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "institutions")
@Data
@NoArgsConstructor
public class Institution {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String institutionName;

    @NotBlank
    private String website;

    // Yeh secret code hoga jo college students ko dega (e.g. "MIT-CS-2025")
    @Column(unique = true)
    private String accessCode; 

    @OneToOne
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    @JsonIgnore
    private User user;

//    public Institution(String institutionName, String website, String accessCode, User user) {
//        this.institutionName = institutionName;
//        this.website = website;
//        this.accessCode = accessCode;
//        this.user = user;
//    }
    public Institution(String institutionName, String website, String accessCode, User user) {
        this.institutionName = institutionName;
        this.website = website;
        this.accessCode = accessCode;
        this.user = user;
    }
}

//package com.project.marketplace.entity;
//
//import jakarta.persistence.*;
//import lombok.*;
//
//import java.util.List;
//
//@Data
//@NoArgsConstructor
//@AllArgsConstructor
//@Entity
//@Table(name = "institutions")
//public class Institution {
//
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    private Long id;
//
//    private String institutionName;
//
//    private String website;
//
//    @Column(unique = true, nullable = false)
//    private String accessCode;
//
//    @OneToMany(mappedBy = "institution")
//    private List<User> developers;
//
//    public Institution(String institutionName, String website, String accessCode) {
//        this.institutionName = institutionName;
//        this.website = website;
//        this.accessCode = accessCode;
//    }
//}
