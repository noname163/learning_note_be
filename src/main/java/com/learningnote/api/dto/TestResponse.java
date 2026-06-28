package com.learningnote.api.dto;

import com.learningnote.domain.LearningTest;
import com.learningnote.domain.TestMode;
import com.learningnote.domain.TestStatus;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record TestResponse(
        Long id,
        Long topicId,
        String topicTitle,
        String title,
        TestMode testMode,
        TestStatus status,
        int totalQuestions,
        Integer timeLimitMinutes,
        boolean allowHint,
        OffsetDateTime startedAt,
        OffsetDateTime submittedAt,
        BigDecimal score,
        OffsetDateTime createdAt,
        List<TestItemResponse> items,
        String warning
) {
    public static TestResponse from(LearningTest test, List<TestItemResponse> items, String warning) {
        return new TestResponse(
                test.getId(),
                test.getTopic().getId(),
                test.getTopic().getTitle(),
                test.getTitle(),
                test.getTestMode(),
                test.getStatus(),
                test.getTotalQuestions(),
                test.getTimeLimitMinutes(),
                test.isAllowHint(),
                test.getStartedAt(),
                test.getSubmittedAt(),
                test.getScore(),
                test.getCreatedAt(),
                items,
                warning
        );
    }
}
