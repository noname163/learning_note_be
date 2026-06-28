package com.learningnote.repository;

import com.learningnote.domain.ReviewSession;
import com.learningnote.domain.ReviewSessionItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ReviewSessionItemRepository extends JpaRepository<ReviewSessionItem, Long> {
    Optional<ReviewSessionItem> findBySessionAndQuestionId(ReviewSession session, Long questionId);
    Optional<ReviewSessionItem> findBySessionAndId(ReviewSession session, Long id);
}
