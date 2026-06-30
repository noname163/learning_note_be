package com.learningnote.service;

import com.learningnote.api.dto.QuestionImportItemDto;
import com.learningnote.domain.QuestionType;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Component
public class QuestionImportValidator {
    public QuestionImportItemDto validate(QuestionImportItemDto item) {
        List<String> errors = new ArrayList<>();
        if (item.questionType() == null) errors.add("questionType is required or invalid");
        if (item.difficulty() == null) errors.add("difficulty is required or invalid");

        if (item.questionType() == QuestionType.MULTIPLE_CHOICE) validateMultipleChoice(item, errors);
        if (item.questionType() == QuestionType.ESSAY && blank(item.questionText())) {
            errors.add("questionText is required");
        }
        if (item.questionType() == QuestionType.FLASHCARD) {
            if (blank(item.frontText())) errors.add("frontText is required");
            if (blank(item.backText())) errors.add("backText is required");
        }

        return new QuestionImportItemDto(
                item.rowNumber(),
                errors.isEmpty(),
                item.questionType(),
                item.difficulty(),
                trim(item.questionText()),
                clean(item.options()),
                trim(item.correctAnswer()),
                trim(item.explanation()),
                trim(item.sampleAnswer()),
                clean(item.gradingCriteria()),
                clean(item.keyPoints()).isEmpty() ? clean(item.gradingCriteria()) : clean(item.keyPoints()),
                clean(item.commonMistakes()),
                clean(item.relatedTopics()),
                clean(item.interviewTips()),
                trim(item.frontText()),
                trim(item.backText()),
                trim(item.hint()),
                clean(item.tags()),
                errors
        );
    }

    private void validateMultipleChoice(QuestionImportItemDto item, List<String> errors) {
        List<String> options = clean(item.options());
        String correctAnswer = trim(item.correctAnswer());
        if (blank(item.questionText())) errors.add("questionText is required");
        if (options.size() < 2) errors.add("options must contain at least 2 answers");
        if (correctAnswer == null) errors.add("correctAnswer is required");
        else if (options.stream().noneMatch(option -> option.equals(correctAnswer))) {
            errors.add("correctAnswer must be one of options");
        }
    }

    private List<String> clean(List<String> values) {
        if (values == null) return List.of();
        return values.stream().map(this::trim).filter(Objects::nonNull).toList();
    }

    private boolean blank(String value) {
        return trim(value) == null;
    }

    private String trim(String value) {
        if (value == null || value.trim().isEmpty()) return null;
        return value.trim();
    }
}
