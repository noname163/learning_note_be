package com.learningnote.repository;

import com.learningnote.domain.Question;
import com.learningnote.domain.QuestionReviewLog;
import com.learningnote.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface QuestionReviewLogRepository extends JpaRepository<QuestionReviewLog, Long> {
    @Query("""
            select count(l) from QuestionReviewLog l
            where l.user = :user
              and l.correct is not null
            """)
    long countAnswered(User user);

    @Query("""
            select count(l) from QuestionReviewLog l
            where l.user = :user
              and l.correct = true
            """)
    long countCorrect(User user);

    @Query("""
            select q from QuestionReviewLog l
            join l.question q
            where l.user = :user
              and q.deleted = false
              and l.correct = false
            group by q
            order by count(l) desc, max(l.reviewedAt) desc
            """)
    List<Question> findHardestQuestions(User user);
}
