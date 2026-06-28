package com.learningnote.api.dto;

import com.learningnote.domain.LearnMode;
import com.learningnote.domain.ReviewSession;
import com.learningnote.domain.ReviewSessionItem;
import com.learningnote.domain.ReviewSessionItemStatus;
import com.learningnote.domain.ReviewSessionStatus;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

public record ReviewSessionResponse(
        Long id,
        LearnMode mode,
        ReviewSessionStatus status,
        Long topicId,
        String topicTitle,
        OffsetDateTime startedAt,
        OffsetDateTime pausedAt,
        OffsetDateTime finishedAt,
        int totalQuestions,
        int answeredQuestions,
        int skippedQuestions,
        int correctQuestions,
        int wrongQuestions,
        int currentPosition,
        int remainingQuestions,
        int completedQuestions,
        boolean applySpacedRepetition,
        ReviewSessionItemResponse currentItem,
        List<ReviewSessionItemResponse> items
) {
    public static ReviewSessionResponse from(ReviewSession session, Map<Long, QuestionResponse> questions) {
        List<ReviewSessionItemResponse> itemResponses = session.getItems().stream()
                .map(item -> ReviewSessionItemResponse.from(item, questions.get(item.getQuestion().getId())))
                .toList();
        ReviewSessionItemResponse currentItem = itemResponses.stream()
                .filter(item -> item.position() == session.getCurrentPosition())
                .findFirst()
                .orElseGet(() -> itemResponses.stream()
                        .filter(item -> item.status() == ReviewSessionItemStatus.PENDING || item.status() == ReviewSessionItemStatus.DRAFT)
                        .findFirst()
                        .orElse(null));
        return new ReviewSessionResponse(
                session.getId(),
                session.getMode(),
                session.getStatus(),
                session.getTopic() == null ? null : session.getTopic().getId(),
                session.getTopic() == null ? null : session.getTopic().getTitle(),
                session.getStartedAt(),
                session.getPausedAt(),
                session.getFinishedAt(),
                session.getTotalQuestions(),
                session.getAnsweredQuestions(),
                session.getSkippedQuestions(),
                session.getCorrectQuestions(),
                session.getWrongQuestions(),
                session.getCurrentPosition(),
                Math.max(0, session.getTotalQuestions() - session.getAnsweredQuestions() - session.getSkippedQuestions()),
                session.getCompletedQuestions(),
                session.isApplySpacedRepetition(),
                currentItem,
                itemResponses
        );
    }
}
