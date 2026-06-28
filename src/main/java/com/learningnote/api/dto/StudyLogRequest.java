package com.learningnote.api.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record StudyLogRequest(
        Long studyPlanId,

        @NotNull(message = "Log date is required")
        LocalDate logDate,

        @NotNull(message = "Learned minutes is required")
        @Min(value = 1, message = "Learned minutes must be positive")
        Integer learnedMinutes,

        String content,

        @NotNull(message = "Confidence is required")
        @Min(value = 1, message = "Confidence must be between 1 and 5")
        @Max(value = 5, message = "Confidence must be between 1 and 5")
        Integer confidence
) {}
