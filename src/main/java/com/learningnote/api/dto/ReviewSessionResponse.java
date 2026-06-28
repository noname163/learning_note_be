package com.learningnote.api.dto;

import com.learningnote.domain.LearnMode;
import com.learningnote.domain.ReviewSession;

import java.time.OffsetDateTime;
import java.util.List;

public record ReviewSessionResponse(
        Long id,
        LearnMode mode,
        Long topicId,
        String topicTitle,
        OffsetDateTime startedAt,
        OffsetDateTime finishedAt,
        int totalQuestions,
        int completedQuestions,
        boolean applySpacedRepetition,
        List<ReviewSessionItemResponse> items
) {
    public static ReviewSessionResponse from(ReviewSession session) {
        return new ReviewSessionResponse(
                session.getId(),
                session.getMode(),
                session.getTopic() == null ? null : session.getTopic().getId(),
                session.getTopic() == null ? null : session.getTopic().getTitle(),
                session.getStartedAt(),
                session.getFinishedAt(),
                session.getTotalQuestions(),
                session.getCompletedQuestions(),
                session.isApplySpacedRepetition(),
                session.getItems().stream().map(ReviewSessionItemResponse::from).toList()
        );
    }
}
