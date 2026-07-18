package com.learningnote.api.dto;

import com.learningnote.domain.ReviewRating;

public record LearnSessionAnswerRequest(
        ReviewRating rating,
        ReviewRating reviewResult,
        String selectedAnswer,
        java.util.List<String> selectedAnswers,
        String userAnswer,
        Boolean isCorrect
) {}
