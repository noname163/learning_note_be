package com.learningnote.service;

import com.learningnote.api.ResourceNotFoundException;
import com.learningnote.api.dto.*;
import com.learningnote.domain.StudyLog;
import com.learningnote.domain.StudyPlan;
import com.learningnote.domain.User;
import com.learningnote.repository.StudyLogRepository;
import com.learningnote.repository.StudyPlanRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

@Service
@Transactional
public class StudyLogService {
    private final CurrentUserService currentUser;
    private final StudyLogRepository logs;
    private final StudyPlanRepository plans;

    public StudyLogService(CurrentUserService currentUser, StudyLogRepository logs, StudyPlanRepository plans) {
        this.currentUser = currentUser;
        this.logs = logs;
        this.plans = plans;
    }

    public List<StudyLogResponse> list() {
        return logs.findByUserOrderByLogDateDescCreatedAtDesc(currentUser.user())
                .stream()
                .map(StudyLogResponse::from)
                .toList();
    }

    public List<StudyLogResponse> today() {
        return logs.findByUserAndLogDateOrderByCreatedAtDesc(currentUser.user(), LocalDate.now())
                .stream()
                .map(StudyLogResponse::from)
                .toList();
    }

    public StudyLogResponse get(long id) {
        return StudyLogResponse.from(log(id));
    }

    public StudyLogResponse create(StudyLogRequest request) {
        StudyLog log = new StudyLog(currentUser.user());
        apply(log, request);
        return StudyLogResponse.from(logs.save(log));
    }

    public StudyLogResponse update(long id, StudyLogRequest request) {
        StudyLog log = log(id);
        apply(log, request);
        return StudyLogResponse.from(log);
    }

    public void delete(long id) {
        logs.delete(log(id));
    }

    public StudyMinutesSummary minutes(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("startDate and endDate are required");
        }
        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("endDate must be on or after startDate");
        }
        User user = currentUser.user();
        List<StudyMinutesByDate> days = logs.sumMinutesByDate(user, startDate, endDate)
                .stream()
                .map(row -> new StudyMinutesByDate((LocalDate) row[0], ((Number) row[1]).longValue()))
                .toList();
        return new StudyMinutesSummary(startDate, endDate, logs.sumMinutes(user, startDate, endDate), days);
    }

    public StudyLogStatsResponse stats() {
        LocalDate today = LocalDate.now();
        LocalDate weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        User user = currentUser.user();
        return new StudyLogStatsResponse(
                logs.sumMinutes(user, today, today),
                logs.sumMinutes(user, weekStart, today),
                streakDays(user, today)
        );
    }

    private StudyLog log(long id) {
        return logs.findByIdAndUser(id, currentUser.user())
                .orElseThrow(() -> new ResourceNotFoundException("Study log not found"));
    }

    private void apply(StudyLog log, StudyLogRequest request) {
        StudyPlan plan = null;
        if (request.studyPlanId() != null) {
            plan = plans.findByIdAndUserAndDeletedFalse(request.studyPlanId(), currentUser.user())
                    .orElseThrow(() -> new ResourceNotFoundException("Study plan not found"));
        }
        log.update(plan, request.logDate(), request.learnedMinutes(), blankToNull(request.content()), request.confidence());
    }

    private int streakDays(User user, LocalDate today) {
        LocalDate cursor = today;
        if (!logs.existsByUserAndLogDate(user, cursor)) {
            cursor = cursor.minusDays(1);
        }
        int streak = 0;
        while (logs.existsByUserAndLogDate(user, cursor)) {
            streak++;
            cursor = cursor.minusDays(1);
        }
        return streak;
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
