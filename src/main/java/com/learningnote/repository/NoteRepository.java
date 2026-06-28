package com.learningnote.repository;

import com.learningnote.domain.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface NoteRepository extends JpaRepository<Note, Long> {
    @Query("""
            select n from Note n
            where n.user = :user
              and n.deleted = false
              and (:topicId is null or n.topic.id = :topicId)
              and (:difficulty is null or n.difficulty = :difficulty)
              and (:tagId is null or exists (select t from n.tags t where t.id = :tagId))
              and (coalesce(trim(:keyword), '') = '' or lower(n.title) like lower(concat('%', trim(:keyword), '%'))
                   or lower(n.content) like lower(concat('%', trim(:keyword), '%')))
            """)
    Page<Note> search(User user, String keyword, Long topicId, Long tagId, NoteDifficulty difficulty, Pageable pageable);

    @Query("""
            select n from Note n
            where n.user = :user
              and n.deleted = false
              and (:topicId is null or n.topic.id = :topicId)
              and (:tagId is null or exists (select t from n.tags t where t.id = :tagId))
              and (coalesce(trim(:keyword), '') = '' or lower(n.title) like lower(concat('%', trim(:keyword), '%'))
                   or lower(n.content) like lower(concat('%', trim(:keyword), '%')))
            order by n.updatedAt desc
            """)
    List<Note> search(User user, String keyword, Long topicId, Long tagId);

    List<Note> findTop5ByUserAndDeletedFalseOrderByUpdatedAtDesc(User user);
    long countByUserAndDeletedFalse(User user);
    Optional<Note> findByIdAndUserAndDeletedFalse(Long id, User user);
    List<Note> findByUserAndDeletedFalseOrderByUpdatedAtDesc(User user);
    boolean existsByUserAndTopicAndTitleIgnoreCaseAndDeletedFalse(User user, LearningTopic topic, String title);

    @Query("""
            select n.difficulty, count(n)
            from Note n
            where n.user = :user
              and n.deleted = false
            group by n.difficulty
            """)
    List<Object[]> countByDifficulty(User user);
}
