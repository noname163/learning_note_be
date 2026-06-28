package com.learningnote.repository;

import com.learningnote.domain.StudyLog;
import com.learningnote.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface StudyLogRepository extends JpaRepository<StudyLog, Long> {
    List<StudyLog> findByUserOrderByLogDateDescCreatedAtDesc(User user);
    List<StudyLog> findByUserAndLogDateOrderByCreatedAtDesc(User user, LocalDate logDate);
    Optional<StudyLog> findByIdAndUser(Long id, User user);

    @Query("""
            select coalesce(sum(l.learnedMinutes), 0)
            from StudyLog l
            where l.user = :user and l.logDate between :startDate and :endDate
            """)
    long sumMinutes(User user, LocalDate startDate, LocalDate endDate);

    @Query("""
            select l.logDate, coalesce(sum(l.learnedMinutes), 0)
            from StudyLog l
            where l.user = :user and l.logDate between :startDate and :endDate
            group by l.logDate
            order by l.logDate
            """)
    List<Object[]> sumMinutesByDate(User user, LocalDate startDate, LocalDate endDate);

    boolean existsByUserAndLogDate(User user, LocalDate logDate);
}
