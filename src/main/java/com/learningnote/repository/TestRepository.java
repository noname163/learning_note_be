package com.learningnote.repository;

import com.learningnote.domain.LearningTest;
import com.learningnote.domain.TestStatus;
import com.learningnote.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public interface TestRepository extends JpaRepository<LearningTest, Long> {
    List<LearningTest> findByUserAndStatusNotOrderByCreatedAtDesc(User user, TestStatus status);
    Optional<LearningTest> findByIdAndUser(Long id, User user);
    long countByUserAndStatusAndSubmittedAtGreaterThanEqual(User user, TestStatus status, OffsetDateTime submittedAt);

    @Query("""
            select coalesce(avg(t.score), 0)
            from LearningTest t
            where t.user = :user
              and t.status = com.learningnote.domain.TestStatus.SUBMITTED
              and t.score is not null
            """)
    BigDecimal averageScore(User user);

    @Query("""
            select t.topic.title, avg(t.score)
            from LearningTest t
            where t.user = :user
              and t.status = com.learningnote.domain.TestStatus.SUBMITTED
              and t.score is not null
            group by t.topic.title
            order by avg(t.score) desc
            """)
    List<Object[]> averageScoreByTopic(User user);

    List<LearningTest> findTop5ByUserAndStatusOrderBySubmittedAtDesc(User user, TestStatus status);
}
