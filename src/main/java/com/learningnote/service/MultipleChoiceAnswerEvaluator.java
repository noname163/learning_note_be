package com.learningnote.service;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class MultipleChoiceAnswerEvaluator {
    public ChoiceEvaluationResult evaluate(List<String> options, List<String> correctAnswers, List<String> selectedAnswers) {
        Set<String> correctKeys = keys(correctAnswers);
        Set<String> selectedKeys = keys(selectedAnswers);
        List<String> correctlySelected = selectedAnswers.stream()
                .filter(answer -> correctKeys.contains(key(answer)))
                .toList();
        List<String> missed = correctAnswers.stream()
                .filter(answer -> !selectedKeys.contains(key(answer)))
                .toList();
        List<String> incorrect = selectedAnswers.stream()
                .filter(answer -> !correctKeys.contains(key(answer)))
                .toList();
        boolean fullyCorrect = correctKeys.equals(selectedKeys);
        BigDecimal score = score(options.size(), correctKeys.size(), correctlySelected.size(), incorrect.size());
        return new ChoiceEvaluationResult(fullyCorrect, score, correctlySelected, missed, incorrect);
    }

    private BigDecimal score(int totalOptions, int totalCorrect, int correctSelections, int incorrectSelections) {
        if (totalOptions <= 0 || totalCorrect <= 0) return BigDecimal.ZERO;
        BigDecimal correctPart = BigDecimal.valueOf(correctSelections)
                .divide(BigDecimal.valueOf(totalCorrect), 6, RoundingMode.HALF_UP);
        BigDecimal incorrectPart = BigDecimal.valueOf(incorrectSelections)
                .divide(BigDecimal.valueOf(totalOptions), 6, RoundingMode.HALF_UP);
        BigDecimal raw = correctPart.subtract(incorrectPart);
        if (raw.compareTo(BigDecimal.ZERO) < 0) return BigDecimal.ZERO;
        if (raw.compareTo(BigDecimal.ONE) > 0) return BigDecimal.ONE;
        return raw.setScale(2, RoundingMode.HALF_UP);
    }

    private Set<String> keys(List<String> values) {
        return values.stream().map(this::key).collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private String key(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }
}
