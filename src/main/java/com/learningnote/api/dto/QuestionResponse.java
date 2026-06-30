package com.learningnote.api.dto;

import com.learningnote.domain.Question;
import com.learningnote.domain.QuestionDifficulty;
import com.learningnote.domain.QuestionReviewStatus;
import com.learningnote.domain.QuestionSourceType;
import com.learningnote.domain.QuestionType;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

public record QuestionResponse(
        Long id,
        Long userId,
        Long topicId,
        String topicTitle,
        Long noteId,
        String noteTitle,
        Long referenceNoteId,
        String referenceNoteTitle,
        QuestionSourceType sourceType,
        QuestionReviewStatus reviewStatus,
        QuestionType questionType,
        String questionText,
        String answer,
        List<String> options,
        String correctAnswer,
        String sampleAnswer,
        String explanation,
        List<String> gradingCriteria,
        List<String> keyPoints,
        List<String> commonMistakes,
        List<String> relatedTopics,
        List<String> interviewTips,
        String frontText,
        String backText,
        String hint,
        QuestionDifficulty difficulty,
        LocalDate nextReviewDate,
        int reviewCount,
        OffsetDateTime lastReviewedAt,
        OffsetDateTime archivedAt,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt,
        boolean isDeleted
) {
    public static QuestionResponse from(Question question) {
        return from(question, List.of(), List.of(), List.of(), List.of(), List.of(), List.of());
    }

    public static QuestionResponse from(Question question, List<String> options, List<String> gradingCriteria) {
        return from(question, options, gradingCriteria, gradingCriteria, List.of(), List.of(), List.of());
    }

    public static QuestionResponse from(Question question, List<String> options, List<String> gradingCriteria,
                                        List<String> keyPoints, List<String> commonMistakes,
                                        List<String> relatedTopics, List<String> interviewTips) {
        return new QuestionResponse(
                question.getId(),
                question.getUser().getId(),
                question.getTopic().getId(),
                question.getTopic().getTitle(),
                question.getReferenceNote() == null ? null : question.getReferenceNote().getId(),
                question.getReferenceNote() == null ? null : question.getReferenceNote().getTitle(),
                question.getReferenceNote() == null ? null : question.getReferenceNote().getId(),
                question.getReferenceNote() == null ? null : question.getReferenceNote().getTitle(),
                question.getSourceType(),
                question.getReviewStatus(),
                question.getQuestionType(),
                question.getQuestionText(),
                question.getAnswer(),
                options,
                question.getCorrectAnswer(),
                question.getSampleAnswer(),
                question.getExplanation(),
                gradingCriteria,
                keyPoints.isEmpty() ? gradingCriteria : keyPoints,
                commonMistakes,
                relatedTopics,
                interviewTips,
                question.getFrontText(),
                question.getBackText(),
                question.getHint(),
                question.getDifficulty(),
                question.getNextReviewDate(),
                question.getReviewCount(),
                question.getLastReviewedAt(),
                question.getArchivedAt(),
                question.getCreatedAt(),
                question.getUpdatedAt(),
                question.isDeleted()
        );
    }
}
