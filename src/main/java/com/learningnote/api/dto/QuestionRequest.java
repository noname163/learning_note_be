package com.learningnote.api.dto;

import com.learningnote.domain.QuestionDifficulty;
import jakarta.validation.constraints.NotNull;
import com.learningnote.domain.QuestionType;

import java.time.LocalDate;
import java.util.List;

public record QuestionRequest(
        Long topicId,

        Long noteId,

        Long referenceNoteId,

        @NotNull(message = "Question type is required")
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

        @NotNull(message = "Difficulty is required")
        QuestionDifficulty difficulty,

        LocalDate nextReviewDate
) {}
