package com.learningnote.repository;

import com.learningnote.domain.LearningTest;
import com.learningnote.domain.TestItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TestItemRepository extends JpaRepository<TestItem, Long> {
    Optional<TestItem> findByIdAndTest(Long id, LearningTest test);
}
