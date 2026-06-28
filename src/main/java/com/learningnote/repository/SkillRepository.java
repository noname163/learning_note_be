package com.learningnote.repository;

import com.learningnote.domain.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface SkillRepository extends JpaRepository<SkillItem, Long> {
    long countByUserAndDeletedFalse(User user);

    long countByUserAndDeletedFalseAndStatus(User user, SkillStatus status);

    Optional<SkillItem> findByIdAndUserAndDeletedFalse(Long id, User user);

    @Query("""
            select s from SkillItem s
            where s.user = :user
              and s.deleted = false
              and (
                    coalesce(trim(:keyword), '') = ''
                    or lower(s.name) like lower(concat('%', trim(:keyword), '%'))
                    or lower(coalesce(s.category, '')) like lower(concat('%', trim(:keyword), '%'))
                  )
              and (:level is null or s.level = :level)
              and (:status is null or s.status = :status)
              and (:confidence is null or s.confidence = :confidence)
            """)
    Page<SkillItem> search(User user, String keyword, SkillLevel level, SkillStatus status, Integer confidence, Pageable pageable);
}
