package com.learningnote.repository;

import com.learningnote.domain.ReviewSession;
import com.learningnote.domain.ReviewSessionStatus;
import com.learningnote.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.time.OffsetDateTime;

public interface ReviewSessionRepository extends JpaRepository<ReviewSession, Long> {
    Optional<ReviewSession> findByIdAndUser(Long id, User user);
    long countByUserAndStartedAtGreaterThanEqual(User user, OffsetDateTime startedAt);
    Optional<ReviewSession> findFirstByUserAndStatusInOrderByUpdatedAtDesc(User user, Collection<ReviewSessionStatus> statuses);
    List<ReviewSession> findByUserOrderByUpdatedAtDesc(User user);
}
