package com.learningnote.repository;

import com.learningnote.domain.Question;
import com.learningnote.domain.QuestionDifficulty;
import com.learningnote.domain.QuestionReviewStatus;
import com.learningnote.domain.QuestionSourceType;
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
              and (:noteId is null or q.referenceNote.id = :noteId)
            order by q.updatedAt desc
            """)
    List<Question> findActive(User user, Long noteId);

    @Query("""
            select q from Question q
            where q.user = :user
              and q.deleted = false
              and (coalesce(trim(:keyword), '') = ''
                   or lower(q.questionText) like lower(concat('%', trim(:keyword), '%'))
                   or lower(q.answer) like lower(concat('%', trim(:keyword), '%'))
                   or lower(q.frontText) like lower(concat('%', trim(:keyword), '%'))
                   or lower(q.backText) like lower(concat('%', trim(:keyword), '%')))
              and (:topicId is null or q.topic.id = :topicId)
              and (:referenceNoteId is null or q.referenceNote.id = :referenceNoteId)
              and (:questionType is null or q.questionType = :questionType)
              and (:difficulty is null or q.difficulty = :difficulty)
              and (:reviewStatus is null or q.reviewStatus = :reviewStatus)
              and (:sourceType is null or q.sourceType = :sourceType)
            order by q.updatedAt desc
            """)
    List<Question> search(User user, String keyword, Long topicId, Long referenceNoteId,
                          QuestionType questionType, QuestionDifficulty difficulty,
                          QuestionReviewStatus reviewStatus, QuestionSourceType sourceType);

    @Query("""
            select q from Question q
            where q.user = :user
              and q.deleted = false
              and q.reviewStatus = com.learningnote.domain.QuestionReviewStatus.ACTIVE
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

    @Query("""
            select q from Question q
            where q.user = :user
              and q.deleted = false
              and q.reviewStatus = com.learningnote.domain.QuestionReviewStatus.ACTIVE
              and q.topic.id = :topicId
              and (:referenceNoteId is null or q.referenceNote.id = :referenceNoteId)
              and (:questionType is null or q.questionType = :questionType)
              and (:difficulty is null or q.difficulty = :difficulty)
            order by q.updatedAt desc
            """)
    List<Question> findPracticePool(User user, Long topicId, Long referenceNoteId,
                                    QuestionType questionType, QuestionDifficulty difficulty);

    long countByUserAndDeletedFalseAndReviewStatusAndNextReviewDateLessThanEqual(User user, QuestionReviewStatus status, LocalDate date);
    long countByUserAndDeletedFalseAndReviewStatus(User user, QuestionReviewStatus status);
    long countByUserAndDeletedFalseAndQuestionType(User user, QuestionType questionType);
    Optional<Question> findByIdAndUserAndDeletedFalse(Long id, User user);

    @Query("""
            select q.questionType, count(q)
            from Question q
            where q.user = :user
              and q.deleted = false
            group by q.questionType
            """)
    List<Object[]> countByType(User user);

    @Query("""
            select q.topic.title, count(q)
            from Question q
            where q.user = :user
              and q.deleted = false
            group by q.topic.title
            order by count(q) desc
            """)
    List<Object[]> countByTopic(User user);
}
