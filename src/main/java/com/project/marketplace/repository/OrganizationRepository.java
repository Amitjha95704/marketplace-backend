package com.project.marketplace.repository;

import com.project.marketplace.entity.Organization;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional; // Import zaroori hai

@Repository
public interface OrganizationRepository extends JpaRepository<Organization, Long> {
    
    // Yeh method zaroori hai OrgController ke liye
    Optional<Organization> findByUserId(Long userId);
}