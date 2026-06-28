package com.learningnote.api.dto;

import com.learningnote.domain.SelfRating;

public record TestAnswerRequest(
        String userAnswer,
        String selectedAnswer,
        SelfRating selfRating
) {
}
