package com.learningnote.api.dto;

import com.learningnote.domain.QuestionDifficulty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record QuestionRequest(
        @NotNull(message = "Note is required")
        Long noteId,

        @NotBlank(message = "Question text is required")
        String questionText,

        @NotBlank(message = "Answer is required")
        String answer,

        String hint,

        @NotNull(message = "Difficulty is required")
        QuestionDifficulty difficulty,

        LocalDate nextReviewDate
) {}
