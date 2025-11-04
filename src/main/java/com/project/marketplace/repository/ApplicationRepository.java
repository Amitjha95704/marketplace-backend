package com.project.marketplace.repository;

import com.project.marketplace.entity.Application;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ApplicationRepository extends JpaRepository<Application, Long> {
    // Project ke ID se uske saare applications fetch karna
    List<Application> findByProjectId(Long projectId);
    
    // Developer ke ID se uske saare applications fetch karna
    List<Application> findByDeveloperId(Long developerId);
}