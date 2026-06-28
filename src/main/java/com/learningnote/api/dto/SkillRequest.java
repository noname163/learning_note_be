package com.learningnote.api.dto;

import com.learningnote.domain.SkillLevel;
import com.learningnote.domain.SkillStatus;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SkillRequest(
        @NotBlank(message = "Name is required")
        @Size(max = 150, message = "Name must be at most 150 characters")
        String name,

        @Size(max = 100, message = "Category must be at most 100 characters")
        String category,

        String description,

        @NotNull(message = "Level is required")
        SkillLevel level,

        @NotNull(message = "Status is required")
        SkillStatus status,

        String proofQuestion,

        String proofAnswer,

        @Min(value = 1, message = "Confidence must be between 1 and 5")
        @Max(value = 5, message = "Confidence must be between 1 and 5")
        Integer confidence
) {
    @AssertTrue(message = "Proof answer is required when status is DONE")
    public boolean isDoneProofValid() {
        return status != SkillStatus.DONE || (proofAnswer != null && !proofAnswer.isBlank());
    }
}
