package com.learningnote.api.dto;

import com.learningnote.domain.Question;
import com.learningnote.domain.QuestionDifficulty;

import java.time.LocalDate;
import java.time.OffsetDateTime;

public record QuestionResponse(
        Long id,
        Long userId,
        Long noteId,
        String noteTitle,
        String questionText,
        String answer,
        String hint,
        QuestionDifficulty difficulty,
        LocalDate nextReviewDate,
        int reviewCount,
        OffsetDateTime lastReviewedAt,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt,
        boolean isDeleted
) {
    public static QuestionResponse from(Question question) {
        return new QuestionResponse(
                question.getId(),
                question.getUser().getId(),
                question.getNote().getId(),
                question.getNote().getTitle(),
                question.getQuestionText(),
                question.getAnswer(),
                question.getHint(),
                question.getDifficulty(),
                question.getNextReviewDate(),
                question.getReviewCount(),
                question.getLastReviewedAt(),
                question.getCreatedAt(),
                question.getUpdatedAt(),
                question.isDeleted()
        );
    }
}
