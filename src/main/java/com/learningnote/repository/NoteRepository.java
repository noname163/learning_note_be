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
              and (coalesce(trim(:keyword), '') = '' or lower(n.title) like lower(concat('%', trim(:keyword), '%'))
                   or lower(n.content) like lower(concat('%', trim(:keyword), '%')))
            """)
    Page<Note> search(User user, String keyword, Long topicId, NoteDifficulty difficulty, Pageable pageable);

    @Query("""
            select n from Note n
            where n.user = :user
              and n.deleted = false
              and (:topicId is null or n.topic.id = :topicId)
              and (coalesce(trim(:keyword), '') = '' or lower(n.title) like lower(concat('%', trim(:keyword), '%'))
                   or lower(n.content) like lower(concat('%', trim(:keyword), '%')))
            order by n.updatedAt desc
            """)
    List<Note> search(User user, String keyword, Long topicId);

    List<Note> findTop5ByUserAndDeletedFalseOrderByUpdatedAtDesc(User user);
    long countByUserAndDeletedFalse(User user);
    Optional<Note> findByIdAndUserAndDeletedFalse(Long id, User user);
}
