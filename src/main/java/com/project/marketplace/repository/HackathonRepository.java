//package com.project.marketplace.repository;
//
//import com.project.marketplace.entity.HackathonRequest;
//import org.springframework.data.jpa.repository.JpaRepository;
//import org.springframework.stereotype.Repository;
//import java.util.List;
//
//@Repository
//public interface HackathonRepository extends JpaRepository<HackathonRequest, Long> {
//    // Newest first
//    List<HackathonRequest> findAllByOrderByCreatedAtDesc();
//}
//

package com.project.marketplace.repository;

import com.project.marketplace.entity.HackathonRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * Repository for managing Hackathon Squad Requests (Team Formation).
 * This interfaces with the 'hackathon_requests' table.
 */
@Repository
public interface HackathonRepository extends JpaRepository<HackathonRequest, Long> {
    
    /**
     * Fetches all squad requests sorted by creation date.
     * Newest requests appear at the top.
     * IMPORTANT: This returns a list of HackathonRequest entities.
     */
    List<HackathonRequest> findAllByOrderByCreatedAtDesc();
}