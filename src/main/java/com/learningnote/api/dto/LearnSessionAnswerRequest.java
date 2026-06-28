package com.learningnote.api.dto;

import com.learningnote.domain.ReviewRating;

public record LearnSessionAnswerRequest(
        ReviewRating rating,
        ReviewRating reviewResult,
        String selectedAnswer,
        String userAnswer,
        Boolean isCorrect
) {}
