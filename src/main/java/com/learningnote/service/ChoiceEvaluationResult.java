package com.learningnote.service;

import java.math.BigDecimal;
import java.util.List;

public record ChoiceEvaluationResult(
        boolean fullyCorrect,
        BigDecimal score,
        List<String> correctlySelected,
        List<String> missedCorrectAnswers,
        List<String> incorrectlySelected
) {}
