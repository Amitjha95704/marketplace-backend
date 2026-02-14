package com.project.marketplace.repository;

import com.project.marketplace.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    Boolean existsByEmail(String email);
    
    Optional<User> findByResetPasswordToken(String token);
    List<User> findByInstitutionId(Long institutionId);
}