package com.learningnote.api.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record TestResultResponse(
        TestResponse test,
        BigDecimal finalScore,
        String level,
        int totalQuestions,
        long correctCount,
        long wrongCount,
        Map<String, BigDecimal> byQuestionType,
        Map<String, BigDecimal> byDifficulty,
        List<TestItemResponse> weakQuestions,
        List<String> suggestedReviewTopics,
        List<String> strengths,
        List<String> needsReview
) {
}
