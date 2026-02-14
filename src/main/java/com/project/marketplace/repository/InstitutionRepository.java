package com.project.marketplace.repository;

import com.project.marketplace.entity.Institution;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface InstitutionRepository extends JpaRepository<Institution, Long> {
    Optional<Institution> findByUserId(Long userId);
    Optional<Institution> findByAccessCode(String accessCode); // Access code check karne ke liye
    
    
}

