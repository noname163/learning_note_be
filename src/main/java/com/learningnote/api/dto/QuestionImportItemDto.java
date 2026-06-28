package com.learningnote.api.dto;

import com.learningnote.domain.QuestionDifficulty;
import com.learningnote.domain.QuestionType;

import java.util.List;

public record QuestionImportItemDto(
        Integer rowNumber,
        Boolean valid,
        QuestionType questionType,
        QuestionDifficulty difficulty,
        String questionText,
        List<String> options,
        String correctAnswer,
        String explanation,
        String sampleAnswer,
        List<String> gradingCriteria,
        String frontText,
        String backText,
        String hint,
        List<String> tags,
        List<String> errors
) {}
