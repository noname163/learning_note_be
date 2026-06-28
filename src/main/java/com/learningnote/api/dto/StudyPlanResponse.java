package com.learningnote.api.dto;

import com.learningnote.domain.StudyPlan;
import com.learningnote.domain.StudyPlanStatus;

import java.time.LocalDate;
import java.time.OffsetDateTime;

public record StudyPlanResponse(
        Long id,
        Long userId,
        String title,
        String goal,
        LocalDate startDate,
        LocalDate endDate,
        Integer dailyTargetMinutes,
        StudyPlanStatus status,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt,
        boolean isDeleted
) {
    public static StudyPlanResponse from(StudyPlan plan) {
        return new StudyPlanResponse(
                plan.getId(),
                plan.getUser().getId(),
                plan.getTitle(),
                plan.getGoal(),
                plan.getStartDate(),
                plan.getEndDate(),
                plan.getDailyTargetMinutes(),
                plan.getStatus(),
                plan.getCreatedAt(),
                plan.getUpdatedAt(),
                plan.isDeleted()
        );
    }
}
