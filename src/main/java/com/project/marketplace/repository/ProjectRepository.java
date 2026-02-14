package com.project.marketplace.repository;

import com.project.marketplace.entity.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {
    // Organization ke ID se uske saare projects fetch karna
    List<Project> findByOrganizationId(Long organizationId);
    
 // --- NEW SEARCH QUERY ---
    // This searches for the 'query' inside Title OR Description OR Required Tools
    // It uses LOWER() to make it case-insensitive (e.g., "react" matches "React")
    @Query("SELECT p FROM Project p WHERE " +
           "LOWER(p.title) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(p.description) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(p.requiredTools) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<Project> searchProjects(@Param("query") String query);
}