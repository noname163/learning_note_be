package com.learningnote.api.dto;

import com.learningnote.domain.ReviewRating;
import jakarta.validation.constraints.NotNull;

public record QuestionReviewRequest(
        @NotNull(message = "Rating is required")
        ReviewRating rating,

        String selectedAnswer,

        java.util.List<String> selectedAnswers,

        String userAnswer,

        Boolean isCorrect
) {}
