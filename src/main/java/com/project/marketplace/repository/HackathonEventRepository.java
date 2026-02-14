//package com.project.marketplace.repository;
//
//import com.project.marketplace.entity.HackathonEvent;
//import org.springframework.data.jpa.repository.JpaRepository;
//import org.springframework.stereotype.Repository;
//import java.util.List;
//
//@Repository
//public interface HackathonEventRepository extends JpaRepository<HackathonEvent, Long> {
//    // Newest events first
//    List<HackathonEvent> findAllByOrderByCreatedAtDesc();
//}

package com.project.marketplace.repository;

import com.project.marketplace.entity.HackathonEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface HackathonEventRepository extends JpaRepository<HackathonEvent, Long> {

    // IMPORTANT: Ensure this returns List<HackathonEvent>
    List<HackathonEvent> findAllByOrderByCreatedAtDesc();

    @Query("SELECT h FROM HackathonEvent h WHERE " +
           "(:state IS NULL OR :state = '' OR LOWER(h.state) = LOWER(:state)) AND " +
           "(:city IS NULL OR :city = '' OR LOWER(h.city) LIKE LOWER(CONCAT('%', :city, '%')))")
    List<HackathonEvent> searchEvents(@Param("state") String state, @Param("city") String city);
}