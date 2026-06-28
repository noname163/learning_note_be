package com.learningnote.repository;

import com.learningnote.domain.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface TopicRepository extends JpaRepository<LearningTopic, Long> {
    List<LearningTopic> findByUserAndDeletedFalseOrderByUpdatedAtDesc(User user);

    long countByUserAndDeletedFalse(User user);

    Optional<LearningTopic> findByIdAndUserAndDeletedFalse(Long id, User user);

    @Query("""
            select t from LearningTopic t
            where t.user = :user
              and t.deleted = false
              and (coalesce(trim(:keyword), '') = '' or lower(t.title) like lower(concat('%', trim(:keyword), '%')))
              and (:priority is null or t.priority = :priority)
              and (:status is null or t.status = :status)
            """)
    Page<LearningTopic> search(User user, String keyword, TopicPriority priority, TopicStatus status, Pageable pageable);

    @Query("""
            select t.status, count(t)
            from LearningTopic t
            where t.user = :user
              and t.deleted = false
            group by t.status
            """)
    List<Object[]> countByStatus(User user);
}
