package com.learningnote.api.dto;

import com.learningnote.domain.ReviewSessionItem;
import com.learningnote.domain.ReviewSessionItemStatus;
import com.learningnote.domain.ReviewRating;

import java.time.OffsetDateTime;
import java.util.List;

public record ReviewSessionItemResponse(
        Long id,
        Long questionId,
        ReviewSessionItemStatus status,
        int position,
        String selectedAnswer,
        List<String> selectedAnswers,
        String userAnswer,
        Boolean isCorrect,
        ReviewRating reviewResult,
        OffsetDateTime answeredAt,
        OffsetDateTime skippedAt,
        String answerDraft,
        OffsetDateTime submittedAt,
        OffsetDateTime updatedAt,
        int answerVersion,
        QuestionResponse question
) {
    public static ReviewSessionItemResponse from(ReviewSessionItem item, QuestionResponse question) {
        return from(item, question, List.of());
    }

    public static ReviewSessionItemResponse from(ReviewSessionItem item, QuestionResponse question, List<String> selectedAnswers) {
        return new ReviewSessionItemResponse(
                item.getId(),
                item.getQuestion().getId(),
                item.getStatus(),
                item.getPosition(),
                item.getSelectedAnswer(),
                selectedAnswers,
                item.getUserAnswer(),
                item.getCorrect(),
                item.getReviewResult(),
                item.getAnsweredAt(),
                item.getSkippedAt(),
                item.getAnswerDraft(),
                item.getSubmittedAt(),
                item.getUpdatedAt(),
                item.getAnswerVersion(),
                question
        );
    }
}
