package com.learningnote.service;

import com.learningnote.api.ResourceNotFoundException;
import com.learningnote.api.dto.LearnSessionAnswerRequest;
import com.learningnote.api.dto.LearnSessionNavigateRequest;
import com.learningnote.api.dto.LearnSessionRequest;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.learningnote.api.dto.LearnSessionSummaryResponse;
import com.learningnote.api.dto.QuestionResponse;
import com.learningnote.api.dto.ReviewSessionItemResponse;
import com.learningnote.api.dto.ReviewSessionResponse;
import com.learningnote.domain.LearnNavigationDirection;
import com.learningnote.domain.LearnMode;
import com.learningnote.domain.LearningTopic;
import com.learningnote.domain.PracticeOrder;
import com.learningnote.domain.Question;
import com.learningnote.domain.QuestionReviewLog;
import com.learningnote.domain.QuestionReviewStatus;
import com.learningnote.domain.QuestionType;
import com.learningnote.domain.ReviewRating;
import com.learningnote.domain.ReviewSession;
import com.learningnote.domain.ReviewSessionItem;
import com.learningnote.domain.ReviewSessionItemStatus;
import com.learningnote.domain.ReviewSessionStatus;
import com.learningnote.domain.User;
import com.learningnote.repository.NoteRepository;
import com.learningnote.repository.QuestionRepository;
import com.learningnote.repository.QuestionReviewLogRepository;
import com.learningnote.repository.ReviewSessionItemRepository;
import com.learningnote.repository.ReviewSessionRepository;
import com.learningnote.repository.TopicRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class LearnSessionService {
    private final CurrentUserService currentUser;
    private final TopicRepository topics;
    private final NoteRepository notes;
    private final QuestionRepository questions;
    private final ReviewSessionRepository sessions;
    private final ReviewSessionItemRepository items;
    private final QuestionReviewLogRepository reviewLogs;
    private final ObjectMapper objectMapper;
    private final MultipleChoiceAnswerEvaluator choiceEvaluator;

    public LearnSessionService(CurrentUserService currentUser, TopicRepository topics, NoteRepository notes,
                               QuestionRepository questions, ReviewSessionRepository sessions,
                               ReviewSessionItemRepository items, QuestionReviewLogRepository reviewLogs,
                               ObjectMapper objectMapper, MultipleChoiceAnswerEvaluator choiceEvaluator) {
        this.currentUser = currentUser;
        this.topics = topics;
        this.notes = notes;
        this.questions = questions;
        this.sessions = sessions;
        this.items = items;
        this.reviewLogs = reviewLogs;
        this.objectMapper = objectMapper;
        this.choiceEvaluator = choiceEvaluator;
    }

    public ReviewSessionResponse create(LearnSessionRequest request) {
        User user = currentUser.user();
        LearnMode mode = request.mode() == null ? LearnMode.PRACTICE : request.mode();
        LearningTopic topic = request.topicId() == null ? null : topic(request.topicId(), user);
        List<Question> selected = selectQuestions(user, topic, mode, request);
        boolean applySpacedRepetition = request.applySpacedRepetition() == null || request.applySpacedRepetition();
        ReviewSession session = sessions.save(new ReviewSession(user, topic, mode, selected.size(), applySpacedRepetition));
        for (int index = 0; index < selected.size(); index++) {
            items.save(new ReviewSessionItem(session, selected.get(index), index + 1));
        }
        sessions.flush();
        return response(session(user, session.getId()));
    }

    public List<ReviewSessionResponse> list() {
        User user = currentUser.user();
        return sessions.findByUserOrderByUpdatedAtDesc(user).stream()
                .limit(25)
                .map(this::response)
                .toList();
    }

    public ReviewSessionResponse active() {
        User user = currentUser.user();
        return sessions.findFirstByUserAndStatusInOrderByUpdatedAtDesc(user,
                        List.of(ReviewSessionStatus.CREATED, ReviewSessionStatus.IN_PROGRESS, ReviewSessionStatus.PAUSED))
                .map(this::response)
                .orElse(null);
    }

    public ReviewSessionResponse get(long sessionId) {
        return response(session(currentUser.user(), sessionId));
    }

    public ReviewSessionResponse start(long sessionId) {
        ReviewSession session = session(currentUser.user(), sessionId);
        session.start();
        return response(session);
    }

    public ReviewSessionResponse pause(long sessionId) {
        ReviewSession session = session(currentUser.user(), sessionId);
        session.pause();
        return response(session);
    }

    public ReviewSessionResponse resume(long sessionId) {
        ReviewSession session = session(currentUser.user(), sessionId);
        session.resume();
        return response(session);
    }

    public ReviewSessionResponse answer(long sessionId, long itemId, LearnSessionAnswerRequest request) {
        User user = currentUser.user();
        ReviewSession session = session(user, sessionId);
        ensureOpen(session);
        session.start();
        ReviewSessionItem item = items.findBySessionAndId(session, itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Session item not found"));
        Question question = item.getQuestion();
        if (question.getReviewStatus() != QuestionReviewStatus.ACTIVE) {
            item.archive();
            throw new IllegalArgumentException("Only active questions can be reviewed");
        }
        if (item.getStatus() == ReviewSessionItemStatus.ANSWERED || item.getStatus() == ReviewSessionItemStatus.ARCHIVED) {
            throw new IllegalArgumentException("Use edit answer for completed items");
        }
        ReviewRating rating = resolveRating(question, request);
        Boolean correct = resolveCorrect(question, request);
        if (session.isApplySpacedRepetition()) question.review(rating);
        reviewLogs.save(new QuestionReviewLog(question, user, session, rating,
                firstSelectedAnswer(request), toJson(selectedAnswers(request)), trimToNull(request.userAnswer()), correct));
        item.answer(firstSelectedAnswer(request), toJson(selectedAnswers(request)), trimToNull(request.userAnswer()), correct, rating);
        session.moveTo(item.getPosition());
        session.recalculateProgress();
        return response(session);
    }

    public ReviewSessionResponse editAnswer(long sessionId, long itemId, LearnSessionAnswerRequest request) {
        User user = currentUser.user();
        ReviewSession session = session(user, sessionId);
        ensureOpen(session);
        ReviewSessionItem item = items.findBySessionAndId(session, itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Session item not found"));
        if (item.getStatus() != ReviewSessionItemStatus.ANSWERED) throw new IllegalArgumentException("Only answered items can be edited");
        Question question = item.getQuestion();
        if (question.getReviewStatus() != QuestionReviewStatus.ACTIVE) {
            item.archive();
            throw new IllegalArgumentException("Only active questions can be reviewed");
        }
        ReviewRating rating = resolveRating(question, request);
        Boolean correct = resolveCorrect(question, request);
        item.revise(firstSelectedAnswer(request), toJson(selectedAnswers(request)), trimToNull(request.userAnswer()), correct, rating);
        if (session.isApplySpacedRepetition()) question.applyReviewSchedule(rating);
        reviewLogs.save(new QuestionReviewLog(question, user, session, rating,
                firstSelectedAnswer(request), toJson(selectedAnswers(request)), trimToNull(request.userAnswer()), correct, true, item.getAnswerVersion()));
        session.moveTo(item.getPosition());
        session.recalculateProgress();
        return response(session);
    }

    public ReviewSessionResponse draft(long sessionId, long itemId, LearnSessionAnswerRequest request) {
        ReviewSession session = session(currentUser.user(), sessionId);
        ensureOpen(session);
        session.start();
        ReviewSessionItem item = items.findBySessionAndId(session, itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Session item not found"));
        if (item.getStatus() == ReviewSessionItemStatus.ARCHIVED) throw new IllegalArgumentException("Archived items cannot be drafted");
        if (item.getStatus() == ReviewSessionItemStatus.ANSWERED) throw new IllegalArgumentException("Use edit answer for answered items");
        ReviewRating rating = request.reviewResult() == null ? request.rating() : request.reviewResult();
        item.draft(firstSelectedAnswer(request), toJson(selectedAnswers(request)), trimToNull(request.userAnswer()), rating);
        session.moveTo(item.getPosition());
        session.recalculateProgress();
        return response(session);
    }

    public ReviewSessionResponse skip(long sessionId, long itemId) {
        ReviewSession session = session(currentUser.user(), sessionId);
        ensureOpen(session);
        session.start();
        ReviewSessionItem item = items.findBySessionAndId(session, itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Session item not found"));
        if (item.getStatus() == ReviewSessionItemStatus.ANSWERED || item.getStatus() == ReviewSessionItemStatus.ARCHIVED) {
            throw new IllegalArgumentException("Session item is already completed");
        }
        item.skip();
        session.moveTo(item.getPosition());
        session.recalculateProgress();
        return response(session);
    }

    public ReviewSessionResponse archiveItem(long sessionId, long itemId) {
        ReviewSession session = session(currentUser.user(), sessionId);
        ensureOpen(session);
        ReviewSessionItem item = items.findBySessionAndId(session, itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Session item not found"));
        item.getQuestion().archive();
        item.archive();
        session.moveTo(item.getPosition());
        session.recalculateProgress();
        return response(session);
    }

    public ReviewSessionResponse navigate(long sessionId, LearnSessionNavigateRequest request) {
        ReviewSession session = session(currentUser.user(), sessionId);
        ensureOpen(session);
        int target = resolveTargetPosition(session, request);
        session.moveTo(target);
        return response(session);
    }

    public ReviewSessionItemResponse item(long sessionId, long itemId) {
        ReviewSession session = session(currentUser.user(), sessionId);
        ReviewSessionItem item = items.findBySessionAndId(session, itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Session item not found"));
        return ReviewSessionItemResponse.from(item, response(item.getQuestion()), parseJson(item.getSelectedAnswersJson()));
    }

    public ReviewSessionResponse finish(long sessionId) {
        ReviewSession session = session(currentUser.user(), sessionId);
        session.finish();
        return response(session);
    }

    public ReviewSessionResponse cancel(long sessionId) {
        ReviewSession session = session(currentUser.user(), sessionId);
        session.cancel();
        return response(session);
    }

    public LearnSessionSummaryResponse summary(long sessionId) {
        ReviewSession session = session(currentUser.user(), sessionId);
        Map<ReviewRating, Long> counts = new EnumMap<>(ReviewRating.class);
        for (ReviewRating rating : ReviewRating.values()) counts.put(rating, 0L);
        session.getItems().stream()
                .map(ReviewSessionItem::getReviewResult)
                .filter(Objects::nonNull)
                .forEach(rating -> counts.put(rating, counts.get(rating) + 1));
        List<QuestionResponse> needsReview = session.getItems().stream()
                .filter(item -> item.getStatus() == ReviewSessionItemStatus.SKIPPED
                        || Boolean.FALSE.equals(item.getCorrect())
                        || item.getReviewResult() == ReviewRating.AGAIN
                        || item.getReviewResult() == ReviewRating.HARD)
                .map(item -> response(item.getQuestion()))
                .toList();
        List<String> weakTopics = needsReview.stream()
                .collect(Collectors.groupingBy(QuestionResponse::topicTitle, Collectors.counting()))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .map(Map.Entry::getKey)
                .limit(5)
                .toList();
        return LearnSessionSummaryResponse.from(session, counts, needsReview, weakTopics);
    }

    private int resolveTargetPosition(ReviewSession session, LearnSessionNavigateRequest request) {
        if (request != null && request.position() != null) return request.position();
        LearnNavigationDirection direction = request == null || request.direction() == null
                ? LearnNavigationDirection.NEXT
                : request.direction();
        return switch (direction) {
            case NEXT -> Math.min(session.getTotalQuestions(), session.getCurrentPosition() + 1);
            case PREVIOUS -> Math.max(1, session.getCurrentPosition() - 1);
            case LAST -> Math.max(1, session.getTotalQuestions());
            case FIRST_UNANSWERED -> session.getItems().stream()
                    .filter(item -> item.getStatus() == ReviewSessionItemStatus.PENDING
                            || item.getStatus() == ReviewSessionItemStatus.DRAFT
                            || item.getStatus() == ReviewSessionItemStatus.SKIPPED)
                    .map(ReviewSessionItem::getPosition)
                    .findFirst()
                    .orElse(session.getCurrentPosition());
        };
    }

    private List<Question> selectQuestions(User user, LearningTopic topic, LearnMode mode, LearnSessionRequest request) {
        List<Question> pool;
        if (mode == LearnMode.DUE_TODAY) {
            pool = questions.findDueForReview(user, LocalDate.now()).stream()
                    .filter(q -> topic == null || q.getTopic().getId().equals(topic.getId()))
                    .toList();
        } else if (mode == LearnMode.SELECTED_QUESTIONS) {
            List<Long> ids = request.questionIds() == null ? List.of() : new ArrayList<>(new LinkedHashSet<>(request.questionIds()));
            pool = ids.stream().map(id -> questions.findByIdAndUserAndDeletedFalse(id, user)
                            .orElseThrow(() -> new ResourceNotFoundException("Question not found")))
                    .filter(q -> q.getReviewStatus() == QuestionReviewStatus.ACTIVE)
                    .toList();
        } else if (mode == LearnMode.WRONG_QUESTIONS) {
            pool = reviewLogs.findHardestQuestions(user).stream()
                    .filter(q -> q.getReviewStatus() == QuestionReviewStatus.ACTIVE)
                    .filter(q -> topic == null || q.getTopic().getId().equals(topic.getId()))
                    .toList();
        } else {
            if (topic == null) throw new IllegalArgumentException("Topic is required");
            if (request.referenceNoteId() != null) {
                var note = notes.findByIdAndUserAndDeletedFalse(request.referenceNoteId(), user)
                        .orElseThrow(() -> new ResourceNotFoundException("Note not found"));
                if (!note.getTopic().getId().equals(topic.getId())) {
                    throw new IllegalArgumentException("Reference note must belong to the selected topic");
                }
            }
            pool = questions.findPracticePool(user, topic.getId(), request.referenceNoteId(),
                    request.questionType(), request.difficulty());
        }
        List<Question> ordered = new ArrayList<>(pool);
        order(ordered, request.order());
        int limit = request.numberOfQuestions() == null ? ordered.size() : Math.max(0, request.numberOfQuestions());
        return ordered.stream().limit(limit).toList();
    }

    private void order(List<Question> questions, PracticeOrder order) {
        PracticeOrder resolved = order == null ? PracticeOrder.RANDOM : order;
        switch (resolved) {
            case RANDOM -> Collections.shuffle(questions);
            case NEWEST -> questions.sort(Comparator.comparing(Question::getCreatedAt).reversed());
            case HARDEST -> questions.sort(Comparator.comparing(Question::getDifficulty).reversed());
            case LEAST_REVIEWED -> questions.sort(Comparator.comparingInt(Question::getReviewCount));
        }
    }

    private ReviewSession session(User user, long sessionId) {
        return sessions.findByIdAndUser(sessionId, user)
                .orElseThrow(() -> new ResourceNotFoundException("Review session not found"));
    }

    private void ensureOpen(ReviewSession session) {
        if (session.getStatus() == ReviewSessionStatus.FINISHED || session.getStatus() == ReviewSessionStatus.CANCELLED) {
            throw new IllegalArgumentException("Session is already closed");
        }
    }

    private LearningTopic topic(long topicId, User user) {
        return topics.findByIdAndUserAndDeletedFalse(topicId, user)
                .orElseThrow(() -> new ResourceNotFoundException("Topic not found"));
    }

    private Boolean resolveCorrect(Question question, LearnSessionAnswerRequest request) {
        if (request.isCorrect() != null) return request.isCorrect();
        List<String> selected = selectedAnswers(request);
        if (question.getQuestionType() == QuestionType.MULTIPLE_CHOICE && !selected.isEmpty()) {
            if (!parseJson(question.getOptionsJson()).isEmpty()
                    && selected.stream().map(this::key).anyMatch(answer -> !normalizedSet(parseJson(question.getOptionsJson())).contains(answer))) {
                throw new IllegalArgumentException("Selected answer must be one of the options");
            }
            return choiceEvaluator.evaluate(parseJson(question.getOptionsJson()), correctAnswers(question), selected).fullyCorrect();
        }
        return null;
    }

    private ReviewRating resolveRating(Question question, LearnSessionAnswerRequest request) {
        ReviewRating rating = request.reviewResult() == null ? request.rating() : request.reviewResult();
        if (question.getQuestionType() == QuestionType.MULTIPLE_CHOICE) {
            if (selectedAnswers(request).isEmpty()) throw new IllegalArgumentException("Selected answer is required");
            if (rating == null) return Boolean.TRUE.equals(resolveCorrect(question, request)) ? ReviewRating.GOOD : ReviewRating.AGAIN;
            return rating;
        }
        if (rating == null) throw new IllegalArgumentException("Review result is required");
        return rating;
    }

    private ReviewSessionResponse response(ReviewSession session) {
        Map<Long, QuestionResponse> questionResponses = session.getItems().stream()
                .map(ReviewSessionItem::getQuestion)
                .collect(Collectors.toMap(Question::getId, this::response, (left, right) -> left));
        return ReviewSessionResponse.from(session, questionResponses);
    }

    private QuestionResponse response(Question question) {
        List<String> gradingCriteria = parseJson(question.getGradingCriteria());
        List<String> keyPoints = parseJson(question.getKeyPointsJson());
        return QuestionResponse.from(question, parseJson(question.getOptionsJson()), correctAnswers(question), gradingCriteria,
                keyPoints.isEmpty() ? gradingCriteria : keyPoints,
                parseJson(question.getCommonMistakesJson()),
                parseJson(question.getRelatedTopicsJson()),
                parseJson(question.getInterviewTipsJson()));
    }

    private List<String> parseJson(String value) {
        if (value == null || value.isBlank()) return List.of();
        try {
            return objectMapper.readValue(value, new TypeReference<>() {});
        } catch (JsonProcessingException e) {
            return List.of();
        }
    }

    private List<String> selectedAnswers(LearnSessionAnswerRequest request) {
        List<String> selected = request.selectedAnswers() == null ? List.of() : request.selectedAnswers().stream().map(this::trimToNull).filter(Objects::nonNull).toList();
        if (selected.isEmpty() && trimToNull(request.selectedAnswer()) != null) selected = List.of(trimToNull(request.selectedAnswer()));
        return selected;
    }

    private String firstSelectedAnswer(LearnSessionAnswerRequest request) {
        List<String> selected = selectedAnswers(request);
        return selected.isEmpty() ? null : selected.get(0);
    }

    private List<String> correctAnswers(Question question) {
        List<String> answers = parseJson(question.getCorrectAnswersJson());
        if (answers.isEmpty() && trimToNull(question.getCorrectAnswer()) != null) return List.of(trimToNull(question.getCorrectAnswer()));
        return answers;
    }

    private String toJson(List<String> values) {
        if (values == null || values.isEmpty()) return null;
        try {
            return objectMapper.writeValueAsString(values);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Invalid selected answers");
        }
    }

    private Set<String> normalizedSet(List<String> values) {
        return values.stream().map(this::key).collect(Collectors.toSet());
    }

    private String key(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }

    private String trimToNull(String value) {
        if (value == null || value.trim().isEmpty()) return null;
        return value.trim();
    }
}
