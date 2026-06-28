package com.learningnote.api.dto;

import com.learningnote.domain.ReviewRating;
import com.learningnote.domain.ReviewSession;

import java.time.Duration;
import java.util.List;
import java.util.Map;

public record LearnSessionSummaryResponse(
        Long id,
        int totalQuestions,
        int answeredQuestions,
        int skippedQuestions,
        int correctQuestions,
        int wrongQuestions,
        double accuracy,
        Map<ReviewRating, Long> reviewCounts,
        long timeSpentSeconds,
        List<QuestionResponse> questionsNeedReview,
        List<String> weakTopics
) {
    public static LearnSessionSummaryResponse from(ReviewSession session, Map<ReviewRating, Long> reviewCounts,
                                                   List<QuestionResponse> questionsNeedReview, List<String> weakTopics) {
        long seconds = 0;
        if (session.getStartedAt() != null) {
            var end = session.getFinishedAt() == null ? java.time.OffsetDateTime.now() : session.getFinishedAt();
            seconds = Math.max(0, Duration.between(session.getStartedAt(), end).toSeconds());
        }
        double accuracy = session.getAnsweredQuestions() == 0
                ? 0
                : Math.round((session.getCorrectQuestions() * 10000.0 / session.getAnsweredQuestions())) / 100.0;
        return new LearnSessionSummaryResponse(
                session.getId(),
                session.getTotalQuestions(),
                session.getAnsweredQuestions(),
                session.getSkippedQuestions(),
                session.getCorrectQuestions(),
                session.getWrongQuestions(),
                accuracy,
                reviewCounts,
                seconds,
                questionsNeedReview,
                weakTopics
        );
    }
}
