package com.learningnote.api.dto;

import com.learningnote.domain.TestItem;
import com.learningnote.domain.SelfRating;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record TestItemResponse(
        Long id,
        int position,
        QuestionResponse question,
        String userAnswer,
        String selectedAnswer,
        Boolean isCorrect,
        SelfRating selfRating,
        BigDecimal score,
        OffsetDateTime reviewedAt
) {
    public static TestItemResponse from(TestItem item, QuestionResponse question) {
        return new TestItemResponse(
                item.getId(),
                item.getPosition(),
                question,
                item.getUserAnswer(),
                item.getSelectedAnswer(),
                item.getCorrect(),
                item.getSelfRating(),
                item.getScore(),
                item.getReviewedAt()
        );
    }
}
