package com.learningnote.api.dto;

import com.learningnote.domain.ReviewSessionItem;
import com.learningnote.domain.ReviewSessionItemStatus;

public record ReviewSessionItemResponse(
        Long id,
        Long questionId,
        ReviewSessionItemStatus status,
        int position,
        QuestionResponse question
) {
    public static ReviewSessionItemResponse from(ReviewSessionItem item) {
        return new ReviewSessionItemResponse(
                item.getId(),
                item.getQuestion().getId(),
                item.getStatus(),
                item.getPosition(),
                QuestionResponse.from(item.getQuestion())
        );
    }
}
