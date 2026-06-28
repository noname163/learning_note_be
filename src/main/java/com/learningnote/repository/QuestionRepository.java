package com.learningnote.repository;

import com.learningnote.domain.Question;
import com.learningnote.domain.QuestionType;
import com.learningnote.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface QuestionRepository extends JpaRepository<Question, Long> {
    @Query("""
            select q from Question q
            where q.user = :user
              and q.deleted = false
              and q.note is not null
              and (:noteId is null or q.note.id = :noteId)
            order by q.updatedAt desc
            """)
    List<Question> findActive(User user, Long noteId);

    @Query("""
            select q from Question q
            where q.user = :user
              and q.deleted = false
              and q.note is not null
              and q.nextReviewDate <= :date
            order by case
                when q.difficulty = com.learningnote.domain.QuestionDifficulty.HARD then 0
                when q.difficulty = com.learningnote.domain.QuestionDifficulty.MEDIUM then 1
                else 2
              end,
              q.nextReviewDate asc,
              q.updatedAt desc
            """)
    List<Question> findDueForReview(User user, LocalDate date);

    long countByUserAndDeletedFalseAndNextReviewDateLessThanEqual(User user, LocalDate date);
    long countByUserAndDeletedFalseAndQuestionType(User user, QuestionType questionType);
    Optional<Question> findByIdAndUserAndDeletedFalse(Long id, User user);
}
