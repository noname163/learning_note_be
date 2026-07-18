package com.learningnote.api.dto;

import com.learningnote.domain.QuestionDifficulty;
import com.learningnote.domain.ChoiceMode;
import com.learningnote.domain.QuestionType;

import java.util.List;

public record QuestionImportItemDto(
        Integer rowNumber,
        Boolean valid,
        QuestionType questionType,
        QuestionDifficulty difficulty,
        String questionText,
        List<String> options,
        ChoiceMode choiceMode,
        String correctAnswer,
        List<String> correctAnswers,
        String explanation,
        String sampleAnswer,
        List<String> gradingCriteria,
        List<String> keyPoints,
        List<String> commonMistakes,
        List<String> relatedTopics,
        List<String> interviewTips,
        String frontText,
        String backText,
        String hint,
        List<String> tags,
        List<String> errors
) {}
