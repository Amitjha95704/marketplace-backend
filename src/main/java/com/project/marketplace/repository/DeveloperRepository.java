////package com.project.marketplace.repository;
////
////import com.project.marketplace.entity.Developer;
////import org.springframework.data.jpa.repository.JpaRepository;
////import org.springframework.data.jpa.repository.Query;
////import org.springframework.data.repository.query.Param;
////import org.springframework.stereotype.Repository;
////
////import java.util.List;
////import java.util.Optional; // Import zaroori hai
////
////@Repository
////public interface DeveloperRepository extends JpaRepository<Developer, Long> {
////    
////    // Yeh method zaroori hai DeveloperController ke liye
////    Optional<Developer> findByUserId(Long userId);
////    
////    @Query("SELECT d FROM Developer d WHERE d.user.institution.id = :institutionId")
////    List<Developer> findAllByInstitutionId(@Param("institutionId") Long institutionId);
////
////}
//
//package com.project.marketplace.repository;
//
//import com.project.marketplace.entity.Developer;
//import com.project.marketplace.entity.VerificationStatus;
//import org.springframework.data.jpa.repository.JpaRepository;
//import org.springframework.data.jpa.repository.Query;
//import org.springframework.data.repository.query.Param;
//import org.springframework.stereotype.Repository;
//
//import java.util.List;
//import java.util.Optional;
//
//@Repository
//public interface DeveloperRepository extends JpaRepository<Developer, Long> {
//    
//    Optional<Developer> findByUserId(Long userId);
//
//    // --- MAGIC QUERY ---
//    // Explicit join to ensure the path is correct
//    @Query("SELECT d FROM Developer d JOIN d.user u WHERE u.institution.id = :institutionId")
//    List<Developer> findAllByInstitutionId(@Param("institutionId") Long institutionId);
//
//    // --- FILTER BY STATUS QUERY ---
//    @Query("SELECT d FROM Developer d JOIN d.user u WHERE u.institution.id = :institutionId AND u.institutionStatus = :status")
//    List<Developer> findByInstitutionIdAndStatus(
//        @Param("institutionId") Long institutionId, 
//        @Param("status") VerificationStatus status
//    );
//}


package com.project.marketplace.repository;

import com.project.marketplace.entity.Developer;
import com.project.marketplace.entity.VerificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeveloperRepository extends JpaRepository<Developer, Long> {
    
    Optional<Developer> findByUserId(Long userId);

    // --- UPDATED LOGIC: ACCESS CODE SE SEARCH ---
    
    // 1. Saare students jo is access code se register huye hain
    @Query("SELECT d FROM Developer d WHERE d.user.enteredAccessCode = :accessCode")
    List<Developer> findAllByEnteredAccessCode(@Param("accessCode") String accessCode);

    // 2. Access code aur status (Pending/Approved) ke hisaab se filter
    @Query("SELECT d FROM Developer d WHERE d.user.enteredAccessCode = :accessCode AND d.user.institutionStatus = :status")
    List<Developer> findByAccessCodeAndStatus(
        @Param("accessCode") String accessCode, 
        @Param("status") VerificationStatus status
    );
}