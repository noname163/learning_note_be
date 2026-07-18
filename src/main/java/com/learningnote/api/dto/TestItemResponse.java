package com.learningnote.api.dto;

import com.learningnote.domain.TestItem;
import com.learningnote.domain.SelfRating;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record TestItemResponse(
        Long id,
        int position,
        QuestionResponse question,
        String userAnswer,
        String selectedAnswer,
        List<String> selectedAnswers,
        Boolean isCorrect,
        SelfRating selfRating,
        BigDecimal score,
        OffsetDateTime reviewedAt
) {
    public static TestItemResponse from(TestItem item, QuestionResponse question) {
        return from(item, question, List.of());
    }

    public static TestItemResponse from(TestItem item, QuestionResponse question, List<String> selectedAnswers) {
        return new TestItemResponse(
                item.getId(),
                item.getPosition(),
                question,
                item.getUserAnswer(),
                item.getSelectedAnswer(),
                selectedAnswers,
                item.getCorrect(),
                item.getSelfRating(),
                item.getScore(),
                item.getReviewedAt()
        );
    }
}
