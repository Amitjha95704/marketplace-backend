package com.project.marketplace.repository;

import com.project.marketplace.entity.DailyQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.time.LocalDate;

@Repository
public interface DailyQuestionRepository extends JpaRepository<DailyQuestion, Long> {
    // Get question for today
    Optional<DailyQuestion> findByDateAdded(LocalDate date);
    
    // Get latest question (if today's not added yet)
    Optional<DailyQuestion> findTopByOrderByDateAddedDesc();
}