package com.learningnote.repository;

import com.learningnote.domain.StudyPlan;
import com.learningnote.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StudyPlanRepository extends JpaRepository<StudyPlan, Long> {
    List<StudyPlan> findByUserAndDeletedFalseOrderByCreatedAtDesc(User user);
    Optional<StudyPlan> findByIdAndUserAndDeletedFalse(Long id, User user);
}
