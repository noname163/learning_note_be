package com.learningnote.api.dto;

import com.learningnote.domain.Question;
import com.learningnote.domain.QuestionDifficulty;
import com.learningnote.domain.QuestionType;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

public record QuestionResponse(
        Long id,
        Long userId,
        Long noteId,
        String noteTitle,
        QuestionType questionType,
        String questionText,
        String answer,
        List<String> options,
        String correctAnswer,
        String sampleAnswer,
        String explanation,
        List<String> gradingCriteria,
        String frontText,
        String backText,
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
        return from(question, List.of(), List.of());
    }

    public static QuestionResponse from(Question question, List<String> options, List<String> gradingCriteria) {
        return new QuestionResponse(
                question.getId(),
                question.getUser().getId(),
                question.getNote().getId(),
                question.getNote().getTitle(),
                question.getQuestionType(),
                question.getQuestionText(),
                question.getAnswer(),
                options,
                question.getCorrectAnswer(),
                question.getSampleAnswer(),
                question.getExplanation(),
                gradingCriteria,
                question.getFrontText(),
                question.getBackText(),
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
