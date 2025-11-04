package com.project.marketplace.repository;

import com.project.marketplace.entity.Developer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional; // Import zaroori hai

@Repository
public interface DeveloperRepository extends JpaRepository<Developer, Long> {
    
    // Yeh method zaroori hai DeveloperController ke liye
    Optional<Developer> findByUserId(Long userId);
}