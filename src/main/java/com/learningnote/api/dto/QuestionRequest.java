package com.learningnote.api.dto;

import com.learningnote.domain.QuestionDifficulty;
import jakarta.validation.constraints.NotNull;
import com.learningnote.domain.ChoiceMode;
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

        ChoiceMode choiceMode,

        String correctAnswer,

        List<String> correctAnswers,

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
) {
    public QuestionRequest(Long topicId, Long noteId, Long referenceNoteId, QuestionType questionType,
                           String questionText, String answer, List<String> options, String correctAnswer,
                           String sampleAnswer, String explanation, List<String> gradingCriteria,
                           List<String> keyPoints, List<String> commonMistakes, List<String> relatedTopics,
                           List<String> interviewTips, String frontText, String backText, String hint,
                           QuestionDifficulty difficulty, LocalDate nextReviewDate) {
        this(topicId, noteId, referenceNoteId, questionType, questionText, answer, options, null,
                correctAnswer, correctAnswer == null ? List.of() : List.of(correctAnswer), sampleAnswer, explanation,
                gradingCriteria, keyPoints, commonMistakes, relatedTopics, interviewTips,
                frontText, backText, hint, difficulty, nextReviewDate);
    }
}
