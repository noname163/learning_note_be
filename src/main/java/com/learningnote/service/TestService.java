package com.learningnote.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.learningnote.api.ResourceNotFoundException;
import com.learningnote.api.dto.QuestionResponse;
import com.learningnote.api.dto.TestAnswerRequest;
import com.learningnote.api.dto.TestCreateRequest;
import com.learningnote.api.dto.TestItemResponse;
import com.learningnote.api.dto.TestResponse;
import com.learningnote.api.dto.TestResultResponse;
import com.learningnote.domain.LearningTest;
import com.learningnote.domain.LearningTopic;
import com.learningnote.domain.Question;
import com.learningnote.domain.QuestionDifficulty;
import com.learningnote.domain.QuestionReviewStatus;
import com.learningnote.domain.QuestionType;
import com.learningnote.domain.SelfRating;
import com.learningnote.domain.TestItem;
import com.learningnote.domain.TestMode;
import com.learningnote.domain.TestStatus;
import com.learningnote.domain.User;
import com.learningnote.repository.QuestionRepository;
import com.learningnote.repository.TestItemRepository;
import com.learningnote.repository.TestRepository;
import com.learningnote.repository.TopicRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

@Service
@Transactional
public class TestService {
    private static final BigDecimal ZERO = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    private static final BigDecimal ONE_HUNDRED = new BigDecimal("100.00");

    private final CurrentUserService currentUser;
    private final TopicRepository topics;
    private final QuestionRepository questions;
    private final TestRepository tests;
    private final TestItemRepository items;
    private final ObjectMapper objectMapper;
    private final MultipleChoiceAnswerEvaluator choiceEvaluator;

    public TestService(CurrentUserService currentUser, TopicRepository topics, QuestionRepository questions,
                       TestRepository tests, TestItemRepository items, ObjectMapper objectMapper,
                       MultipleChoiceAnswerEvaluator choiceEvaluator) {
        this.currentUser = currentUser;
        this.topics = topics;
        this.questions = questions;
        this.tests = tests;
        this.items = items;
        this.objectMapper = objectMapper;
        this.choiceEvaluator = choiceEvaluator;
    }

    public TestResponse create(TestCreateRequest request) {
        User user = currentUser.user();
        if (request.topicId() == null) throw new IllegalArgumentException("Topic is required");
        LearningTopic topic = topic(request.topicId(), user);
        int requestedCount = request.numberOfQuestions() == null ? 10 : request.numberOfQuestions();
        if (requestedCount <= 0) throw new IllegalArgumentException("Number of questions must be positive");
        List<Question> selected = selectQuestions(user, topic, request, requestedCount);
        if (selected.isEmpty()) throw new IllegalArgumentException("No active questions match the selected filters");

        String title = trimToNull(request.title());
        LearningTest test = tests.save(new LearningTest(
                user,
                topic,
                title == null ? topic.getTitle() + " Test" : title,
                request.testMode() == null ? TestMode.PRACTICE_TEST : request.testMode(),
                selected.size(),
                request.timeLimitMinutes(),
                Boolean.TRUE.equals(request.allowHint())
        ));
        for (int index = 0; index < selected.size(); index++) {
            test.getItems().add(items.save(new TestItem(test, selected.get(index), index + 1)));
        }
        tests.flush();
        String warning = selected.size() < requestedCount
                ? "Only " + selected.size() + " matching questions were available."
                : null;
        return response(test(user, test.getId()), warning);
    }

    public List<TestResponse> list() {
        User user = currentUser.user();
        return tests.findByUserAndStatusNotOrderByCreatedAtDesc(user, TestStatus.CANCELLED).stream()
                .map(test -> response(test, null))
                .toList();
    }

    public TestResponse get(long testId) {
        return response(test(currentUser.user(), testId), null);
    }

    public TestResponse start(long testId) {
        LearningTest test = test(currentUser.user(), testId);
        test.start();
        return response(test, null);
    }

    public TestItemResponse answer(long testId, long itemId, TestAnswerRequest request) {
        LearningTest test = test(currentUser.user(), testId);
        if (test.getStatus() == TestStatus.SUBMITTED || test.getStatus() == TestStatus.CANCELLED) {
            throw new IllegalArgumentException("Test is not accepting answers");
        }
        if (test.getStatus() == TestStatus.CREATED) test.start();
        TestItem item = items.findByIdAndTest(itemId, test)
                .orElseThrow(() -> new ResourceNotFoundException("Test item not found"));
        Question question = item.getQuestion();
        List<String> selectedAnswers = selectedAnswers(request);
        String selectedAnswer = selectedAnswers.isEmpty() ? null : selectedAnswers.get(0);
        String userAnswer = trimToNull(request.userAnswer());
        SelfRating selfRating = request.selfRating();
        Boolean correct = null;
        BigDecimal itemScore;

        if (question.getQuestionType() == QuestionType.MULTIPLE_CHOICE) {
            if (selectedAnswers.isEmpty()) throw new IllegalArgumentException("Selected answer is required");
            if (!parseList(question.getOptionsJson()).isEmpty()
                    && selectedAnswers.stream().map(this::key).anyMatch(answer -> !normalizedSet(parseList(question.getOptionsJson())).contains(answer))) {
                throw new IllegalArgumentException("Selected answer must be one of the options");
            }
            ChoiceEvaluationResult evaluation = choiceEvaluator.evaluate(parseList(question.getOptionsJson()), correctAnswers(question), selectedAnswers);
            correct = evaluation.fullyCorrect();
            itemScore = evaluation.score();
        } else {
            if (selfRating == null) throw new IllegalArgumentException("Self rating is required");
            itemScore = pointsFor(selfRating);
        }

        item.answer(selectedAnswer, toJson(selectedAnswers), userAnswer, correct, selfRating, itemScore.setScale(2, RoundingMode.HALF_UP));
        return itemResponse(item);
    }

    public TestResultResponse submit(long testId) {
        LearningTest test = test(currentUser.user(), testId);
        if (test.getStatus() == TestStatus.CANCELLED) throw new IllegalArgumentException("Cancelled tests cannot be submitted");
        BigDecimal finalScore = calculateFinalScore(test);
        test.submit(finalScore);
        return result(test);
    }

    public TestResultResponse result(long testId) {
        LearningTest test = test(currentUser.user(), testId);
        if (test.getStatus() != TestStatus.SUBMITTED) {
            throw new IllegalArgumentException("Test result is available after submit");
        }
        return result(test);
    }

    public void delete(long testId) {
        LearningTest test = test(currentUser.user(), testId);
        test.cancel();
    }

    private List<Question> selectQuestions(User user, LearningTopic topic, TestCreateRequest request, int requestedCount) {
        List<QuestionType> types = request.questionTypes() == null || request.questionTypes().isEmpty()
                ? List.of((QuestionType[]) QuestionType.values())
                : request.questionTypes();
        List<QuestionDifficulty> difficulties = request.difficulties() == null || request.difficulties().isEmpty()
                ? List.of((QuestionDifficulty[]) QuestionDifficulty.values())
                : request.difficulties();
        Map<Long, Question> selected = new LinkedHashMap<>();
        for (QuestionType type : types) {
            for (QuestionDifficulty difficulty : difficulties) {
                questions.search(user, null, topic.getId(), null, type, difficulty, QuestionReviewStatus.ACTIVE, null)
                        .forEach(question -> selected.putIfAbsent(question.getId(), question));
            }
        }
        List<Question> ordered = new ArrayList<>(selected.values());
        if (Boolean.TRUE.equals(request.randomOrder())) {
            Collections.shuffle(ordered);
        } else {
            ordered.sort(Comparator.comparing(Question::getUpdatedAt).reversed());
        }
        return ordered.stream().limit(requestedCount).toList();
    }

    private TestResultResponse result(LearningTest test) {
        TestResponse response = response(test, null);
        List<TestItemResponse> itemResponses = response.items();
        BigDecimal finalScore = test.getScore() == null ? calculateFinalScore(test) : test.getScore();
        long correctCount = itemResponses.stream().filter(item -> Boolean.TRUE.equals(item.isCorrect())).count();
        long wrongCount = itemResponses.stream()
                .filter(item -> Boolean.FALSE.equals(item.isCorrect()) || (item.score() != null && item.score().compareTo(new BigDecimal("0.80")) < 0))
                .count();
        List<TestItemResponse> weakQuestions = itemResponses.stream()
                .filter(item -> Boolean.FALSE.equals(item.isCorrect()) || (item.score() != null && item.score().compareTo(new BigDecimal("0.80")) < 0))
                .toList();
        Map<String, BigDecimal> byType = averageBy(itemResponses, item -> item.question().questionType().name());
        Map<String, BigDecimal> byDifficulty = averageBy(itemResponses, item -> item.question().difficulty().name());
        List<String> weakAreas = weakQuestions.stream()
                .map(item -> item.question().difficulty() + " " + item.question().questionType().name().replace('_', ' ').toLowerCase())
                .distinct()
                .limit(5)
                .toList();
        List<String> strengths = byType.entrySet().stream()
                .filter(entry -> entry.getValue().compareTo(new BigDecimal("80.00")) >= 0)
                .map(Map.Entry::getKey)
                .toList();
        return new TestResultResponse(
                response,
                finalScore,
                level(finalScore),
                test.getTotalQuestions(),
                correctCount,
                wrongCount,
                byType,
                byDifficulty,
                weakQuestions,
                weakAreas.isEmpty() ? List.of("Practice same topic", "Review wrong questions") : weakAreas,
                strengths,
                weakAreas
        );
    }

    private Map<String, BigDecimal> averageBy(List<TestItemResponse> items, java.util.function.Function<TestItemResponse, String> classifier) {
        Map<String, List<TestItemResponse>> grouped = new LinkedHashMap<>();
        for (TestItemResponse item : items) {
            grouped.computeIfAbsent(classifier.apply(item), key -> new ArrayList<>()).add(item);
        }
        Map<String, BigDecimal> result = new LinkedHashMap<>();
        grouped.forEach((key, value) -> result.put(key, percentage(value)));
        return result;
    }

    private BigDecimal percentage(List<TestItemResponse> items) {
        if (items.isEmpty()) return ZERO;
        BigDecimal earned = items.stream()
                .map(TestItemResponse::score)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return earned.multiply(ONE_HUNDRED).divide(BigDecimal.valueOf(items.size()), 2, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateFinalScore(LearningTest test) {
        if (test.getItems().isEmpty()) return ZERO;
        BigDecimal earned = test.getItems().stream()
                .map(TestItem::getScore)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return earned.multiply(ONE_HUNDRED).divide(BigDecimal.valueOf(test.getItems().size()), 2, RoundingMode.HALF_UP);
    }

    private BigDecimal pointsFor(SelfRating rating) {
        return switch (rating) {
            case AGAIN -> BigDecimal.ZERO;
            case HARD -> new BigDecimal("0.50");
            case GOOD -> new BigDecimal("0.80");
            case EASY -> BigDecimal.ONE;
        };
    }

    private String level(BigDecimal score) {
        if (score.compareTo(new BigDecimal("50.00")) < 0) return "Weak";
        if (score.compareTo(new BigDecimal("70.00")) < 0) return "Need Review";
        if (score.compareTo(new BigDecimal("85.00")) < 0) return "Good";
        return "Strong";
    }

    private TestResponse response(LearningTest test, String warning) {
        List<TestItemResponse> itemResponses = test.getItems().stream().map(this::itemResponse).toList();
        return TestResponse.from(test, itemResponses, warning);
    }

    private TestItemResponse itemResponse(TestItem item) {
        Question question = item.getQuestion();
        List<String> gradingCriteria = parseList(question.getGradingCriteria());
        List<String> keyPoints = parseList(question.getKeyPointsJson());
        QuestionResponse questionResponse = QuestionResponse.from(question,
                parseList(question.getOptionsJson()),
                correctAnswers(question),
                gradingCriteria,
                keyPoints.isEmpty() ? gradingCriteria : keyPoints,
                parseList(question.getCommonMistakesJson()),
                parseList(question.getRelatedTopicsJson()),
                parseList(question.getInterviewTipsJson()));
        return TestItemResponse.from(item, questionResponse, parseList(item.getSelectedAnswersJson()));
    }

    private List<String> parseList(String raw) {
        if (raw == null || raw.isBlank()) return List.of();
        try {
            return objectMapper.readValue(raw, new TypeReference<>() {});
        } catch (Exception e) {
            return new ArrayList<>(new LinkedHashSet<>(List.of(raw.split("\\r?\\n"))));
        }
    }

    private List<String> selectedAnswers(TestAnswerRequest request) {
        List<String> selected = request.selectedAnswers() == null ? List.of() : request.selectedAnswers().stream().map(this::trimToNull).filter(Objects::nonNull).toList();
        if (selected.isEmpty() && trimToNull(request.selectedAnswer()) != null) selected = List.of(trimToNull(request.selectedAnswer()));
        return selected;
    }

    private List<String> correctAnswers(Question question) {
        List<String> answers = parseList(question.getCorrectAnswersJson());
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
        return values.stream().map(this::key).collect(java.util.stream.Collectors.toSet());
    }

    private String key(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }

    private LearningTest test(User user, long testId) {
        return tests.findByIdAndUser(testId, user)
                .orElseThrow(() -> new ResourceNotFoundException("Test not found"));
    }

    private LearningTopic topic(long topicId, User user) {
        return topics.findByIdAndUserAndDeletedFalse(topicId, user)
                .orElseThrow(() -> new ResourceNotFoundException("Topic not found"));
    }

    private String trimToNull(String value) {
        if (value == null || value.trim().isEmpty()) return null;
        return value.trim();
    }
}
