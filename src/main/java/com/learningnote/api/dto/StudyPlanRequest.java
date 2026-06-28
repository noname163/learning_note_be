package com.learningnote.api.dto;

import com.learningnote.domain.StudyPlanStatus;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record StudyPlanRequest(
        @NotBlank(message = "Title is required")
        @Size(max = 150, message = "Title must be at most 150 characters")
        String title,

        String goal,

        LocalDate startDate,

        LocalDate endDate,

        @NotNull(message = "Daily target minutes is required")
        @Min(value = 1, message = "Daily target minutes must be positive")
        Integer dailyTargetMinutes,

        @NotNull(message = "Status is required")
        StudyPlanStatus status
) {
    @AssertTrue(message = "End date must be on or after start date")
    public boolean isDateRangeValid() {
        return startDate == null || endDate == null || !endDate.isBefore(startDate);
    }
}
