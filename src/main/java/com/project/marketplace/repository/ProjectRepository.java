package com.project.marketplace.repository;

import com.project.marketplace.entity.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {
    // Organization ke ID se uske saare projects fetch karna
    List<Project> findByOrganizationId(Long organizationId);
}