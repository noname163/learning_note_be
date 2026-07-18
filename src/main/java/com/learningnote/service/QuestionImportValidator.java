package com.learningnote.service;

import com.learningnote.api.dto.QuestionImportItemDto;
import com.learningnote.domain.ChoiceMode;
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
                item.choiceMode(),
                trim(item.correctAnswer()),
                clean(item.correctAnswers()),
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
        ChoiceMode mode = item.choiceMode() == null ? ChoiceMode.SINGLE : item.choiceMode();
        List<String> correctAnswers = clean(item.correctAnswers());
        if (correctAnswers.isEmpty() && trim(item.correctAnswer()) != null) correctAnswers = List.of(trim(item.correctAnswer()));
        if (blank(item.questionText())) errors.add("questionText is required");
        if (options.size() < 2) errors.add("options must contain at least 2 answers");
        if (correctAnswers.isEmpty()) errors.add("correctAnswers is required");
        else if (correctAnswers.stream().anyMatch(answer -> options.stream().noneMatch(option -> option.equals(answer)))) {
            errors.add("correctAnswers must be one of options");
        }
        if (mode == ChoiceMode.SINGLE && correctAnswers.size() != 1) {
            errors.add("questions.validation.singleChoiceRequiresOneAnswer");
        }
        if (mode == ChoiceMode.MULTIPLE && correctAnswers.size() < 2) {
            errors.add("questions.validation.multipleChoiceRequiresMultipleAnswers");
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
