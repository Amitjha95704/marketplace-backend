package com.project.marketplace.repository;

import com.project.marketplace.entity.ProjectResource;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProjectResourceRepository extends JpaRepository<ProjectResource, Long> {
    // Ek project ke saare resources fetch karein, newest first
    List<ProjectResource> findByProjectIdOrderByCreatedAtDesc(Long projectId);
}