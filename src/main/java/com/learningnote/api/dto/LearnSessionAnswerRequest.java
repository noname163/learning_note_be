package com.learningnote.api.dto;

import com.learningnote.domain.ReviewRating;

public record LearnSessionAnswerRequest(
        ReviewRating rating,
        String selectedAnswer,
        String userAnswer,
        Boolean isCorrect
) {}
