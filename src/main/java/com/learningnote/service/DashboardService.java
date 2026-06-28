package com.learningnote.service;

import com.learningnote.api.dto.DashboardSummaryResponse;
import com.learningnote.api.dto.NoteResponse;
import com.learningnote.api.dto.QuestionResponse;
import com.learningnote.api.dto.SkillCategorySummary;
import com.learningnote.api.dto.TestResponse;
import com.learningnote.domain.NoteDifficulty;
import com.learningnote.domain.QuestionType;
import com.learningnote.domain.QuestionReviewStatus;
import com.learningnote.domain.ReviewSessionStatus;
import com.learningnote.domain.SkillStatus;
import com.learningnote.domain.TestStatus;
import com.learningnote.domain.TopicStatus;
import com.learningnote.domain.User;
import com.learningnote.repository.NoteRepository;
import com.learningnote.repository.QuestionRepository;
import com.learningnote.repository.QuestionReviewLogRepository;
import com.learningnote.repository.ReviewSessionRepository;
import com.learningnote.repository.SkillRepository;
import com.learningnote.repository.StudyLogRepository;
import com.learningnote.repository.TestRepository;
import com.learningnote.repository.TopicRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class DashboardService {
    private final CurrentUserService currentUser;
    private final TopicRepository topics;
    private final NoteRepository notes;
    private final QuestionRepository questions;
    private final QuestionReviewLogRepository reviewLogs;
    private final ReviewSessionRepository reviewSessions;
    private final SkillRepository skills;
    private final StudyLogRepository studyLogs;
    private final TestRepository tests;

    public DashboardService(CurrentUserService currentUser, TopicRepository topics, NoteRepository notes,
            QuestionRepository questions, QuestionReviewLogRepository reviewLogs, ReviewSessionRepository reviewSessions,
            SkillRepository skills, StudyLogRepository studyLogs, TestRepository tests) {
        this.currentUser = currentUser;
        this.topics = topics;
        this.notes = notes;
        this.questions = questions;
        this.reviewLogs = reviewLogs;
        this.reviewSessions = reviewSessions;
        this.skills = skills;
        this.studyLogs = studyLogs;
        this.tests = tests;
    }

    public DashboardSummaryResponse summary() {
        User user = currentUser.user();
        LocalDate today = LocalDate.now();
        LocalDate weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        long answeredReviews = reviewLogs.countAnswered(user);
        Integer reviewAccuracy = answeredReviews == 0
                ? null
                : Math.round((reviewLogs.countCorrect(user) * 100f) / answeredReviews);
        var topicScores = tests.averageScoreByTopic(user);
        String bestTopic = topicScores.isEmpty() ? null : (String) topicScores.get(0)[0];
        String weakestTopic = topicScores.isEmpty() ? null : (String) topicScores.get(topicScores.size() - 1)[0];
        Integer averageTestScore = tests.averageScore(user).intValue();

        return new DashboardSummaryResponse(
                topics.countByUserAndDeletedFalse(user),
                notes.countByUserAndDeletedFalse(user),
                questions.countByUserAndDeletedFalseAndReviewStatusAndNextReviewDateLessThanEqual(user, QuestionReviewStatus.ACTIVE, today),
                questions.countByUserAndDeletedFalseAndReviewStatus(user, QuestionReviewStatus.ACTIVE),
                questions.countByUserAndDeletedFalseAndReviewStatus(user, QuestionReviewStatus.ARCHIVED),
                questions.countByUserAndDeletedFalseAndQuestionType(user, QuestionType.MULTIPLE_CHOICE),
                questions.countByUserAndDeletedFalseAndQuestionType(user, QuestionType.ESSAY),
                questions.countByUserAndDeletedFalseAndQuestionType(user, QuestionType.FLASHCARD),
                reviewAccuracy,
                skills.countByUserAndDeletedFalse(user),
                skills.countByUserAndDeletedFalseAndStatus(user, SkillStatus.DONE),
                studyLogs.sumMinutes(user, today, today),
                studyLogs.sumMinutes(user, weekStart, today),
                reviewSessions.countByUserAndStartedAtGreaterThanEqual(user, weekStart.atStartOfDay().atOffset(java.time.ZoneOffset.UTC)),
                tests.countByUserAndStatusAndSubmittedAtGreaterThanEqual(user, TestStatus.SUBMITTED, weekStart.atStartOfDay().atOffset(java.time.ZoneOffset.UTC)),
                averageTestScore,
                bestTopic,
                weakestTopic,
                topicsByStatus(user),
                notesByDifficulty(user),
                questionsByType(user),
                questionsByTopic(user),
                reviewSessions.findFirstByUserAndStatusInOrderByUpdatedAtDesc(user,
                        List.of(ReviewSessionStatus.CREATED, ReviewSessionStatus.IN_PROGRESS, ReviewSessionStatus.PAUSED))
                        .map(session -> session.getId()).orElse(null),
                skillsByCategory(user),
                notes.findTop5ByUserAndDeletedFalseOrderByUpdatedAtDesc(user).stream().map(NoteResponse::from).toList(),
                questions.findDueForReview(user, today).stream().limit(5).map(QuestionResponse::from).toList(),
                reviewLogs.findHardestQuestions(user).stream().limit(5).map(QuestionResponse::from).toList(),
                tests.findTop5ByUserAndStatusOrderBySubmittedAtDesc(user, TestStatus.SUBMITTED).stream()
                        .map(test -> TestResponse.from(test, List.of(), null))
                        .toList()
        );
    }

    private Map<String, Long> topicsByStatus(User user) {
        Map<String, Long> result = new LinkedHashMap<>();
        for (TopicStatus status : TopicStatus.values()) {
            result.put(status.name(), 0L);
        }
        for (Object[] row : topics.countByStatus(user)) {
            result.put(((TopicStatus) row[0]).name(), ((Number) row[1]).longValue());
        }
        return result;
    }

    private Map<String, Long> notesByDifficulty(User user) {
        Map<String, Long> result = new LinkedHashMap<>();
        for (NoteDifficulty difficulty : NoteDifficulty.values()) {
            result.put(difficulty.name(), 0L);
        }
        for (Object[] row : notes.countByDifficulty(user)) {
            result.put(((NoteDifficulty) row[0]).name(), ((Number) row[1]).longValue());
        }
        return result;
    }

    private Map<String, Long> questionsByType(User user) {
        Map<String, Long> result = new LinkedHashMap<>();
        for (QuestionType type : QuestionType.values()) {
            result.put(type.name(), 0L);
        }
        for (Object[] row : questions.countByType(user)) {
            result.put(((QuestionType) row[0]).name(), ((Number) row[1]).longValue());
        }
        return result;
    }

    private Map<String, Long> questionsByTopic(User user) {
        Map<String, Long> result = new LinkedHashMap<>();
        for (Object[] row : questions.countByTopic(user)) {
            result.put((String) row[0], ((Number) row[1]).longValue());
        }
        return result;
    }

    private List<SkillCategorySummary> skillsByCategory(User user) {
        return skills.countByCategory(user).stream()
                .map(row -> SkillCategorySummary.of(
                        (String) row[0],
                        ((Number) row[1]).longValue(),
                        ((Number) row[2]).longValue()
                ))
                .toList();
    }
}
