package com.learningnote.api.dto;

import com.learningnote.domain.StudyLog;

import java.time.LocalDate;
import java.time.OffsetDateTime;

public record StudyLogResponse(
        Long id,
        Long userId,
        Long studyPlanId,
        String studyPlanTitle,
        LocalDate logDate,
        Integer learnedMinutes,
        String content,
        Integer confidence,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
    public static StudyLogResponse from(StudyLog log) {
        return new StudyLogResponse(
                log.getId(),
                log.getUser().getId(),
                log.getStudyPlan() == null ? null : log.getStudyPlan().getId(),
                log.getStudyPlan() == null ? null : log.getStudyPlan().getTitle(),
                log.getLogDate(),
                log.getLearnedMinutes(),
                log.getContent(),
                log.getConfidence(),
                log.getCreatedAt(),
                log.getUpdatedAt()
        );
    }
}
