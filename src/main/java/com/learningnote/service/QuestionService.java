package com.learningnote.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.learningnote.api.ResourceNotFoundException;
import com.learningnote.api.dto.QuestionRequest;
import com.learningnote.api.dto.QuestionResponse;
import com.learningnote.api.dto.QuestionReviewRequest;
import com.learningnote.domain.LearningTopic;
import com.learningnote.domain.Note;
import com.learningnote.domain.ChoiceMode;
import com.learningnote.domain.Question;
import com.learningnote.domain.QuestionDifficulty;
import com.learningnote.domain.QuestionReviewLog;
import com.learningnote.domain.QuestionReviewStatus;
import com.learningnote.domain.QuestionSourceType;
import com.learningnote.domain.QuestionType;
import com.learningnote.domain.User;
import com.learningnote.repository.NoteRepository;
import com.learningnote.repository.QuestionRepository;
import com.learningnote.repository.QuestionReviewLogRepository;
import com.learningnote.repository.TopicRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.LinkedHashSet;

@Service
@Transactional
public class QuestionService {
    private final CurrentUserService currentUser;
    private final TopicRepository topics;
    private final NoteRepository notes;
    private final QuestionRepository questions;
    private final QuestionReviewLogRepository reviewLogs;
    private final ObjectMapper objectMapper;
    private final MultipleChoiceAnswerEvaluator choiceEvaluator;

    public QuestionService(CurrentUserService currentUser, TopicRepository topics, NoteRepository notes,
                           QuestionRepository questions, QuestionReviewLogRepository reviewLogs,
                           ObjectMapper objectMapper, MultipleChoiceAnswerEvaluator choiceEvaluator) {
        this.currentUser = currentUser;
        this.topics = topics;
        this.notes = notes;
        this.questions = questions;
        this.reviewLogs = reviewLogs;
        this.objectMapper = objectMapper;
        this.choiceEvaluator = choiceEvaluator;
    }

    public List<QuestionResponse> list(Long noteId) {
        User user = currentUser.user();
        if (noteId != null) note(noteId, user);
        return questions.findActive(user, noteId).stream().map(this::response).toList();
    }

    public List<QuestionResponse> search(String keyword, Long topicId, Long referenceNoteId,
                                         QuestionType questionType, QuestionDifficulty difficulty,
                                         QuestionReviewStatus reviewStatus, QuestionSourceType sourceType) {
        User user = currentUser.user();
        if (topicId != null) topic(topicId, user);
        if (referenceNoteId != null) note(referenceNoteId, user);
        return questions.search(user, keyword, topicId, referenceNoteId, questionType, difficulty, reviewStatus, sourceType)
                .stream().map(this::response).toList();
    }

    public List<QuestionResponse> reviewToday() {
        User user = currentUser.user();
        return questions.findDueForReview(user, LocalDate.now()).stream().map(this::response).toList();
    }

    public QuestionResponse get(long id) {
        return response(question(id));
    }

    public QuestionResponse create(QuestionRequest request) {
        User user = currentUser.user();
        Scope scope = resolveScope(user, request.topicId(), request.referenceNoteId(), QuestionSourceType.MANUAL);
        return create(request, scope);
    }

    public QuestionResponse createForTopic(long topicId, QuestionRequest request) {
        User user = currentUser.user();
        Scope scope = resolveScope(user, topicId, null, QuestionSourceType.TOPIC);
        return create(request, scope);
    }

    public QuestionResponse createForNote(long noteId, QuestionRequest request) {
        User user = currentUser.user();
        Note note = note(noteId, user);
        Scope scope = new Scope(note.getTopic(), note, QuestionSourceType.NOTE);
        return create(request, scope);
    }

    public QuestionResponse update(long id, QuestionRequest request) {
        User user = currentUser.user();
        Question question = question(id);
        ValidatedQuestion validated = validate(request);
        Scope scope = resolveScope(user, request.topicId(), request.referenceNoteId(), question.getSourceType());
        question.updateScope(scope.topic(), scope.referenceNote(), scope.sourceType());
        apply(question, validated, request);
        return response(question);
    }

    public QuestionResponse archive(long id) {
        Question question = question(id);
        question.archive();
        return response(question);
    }

    public QuestionResponse restore(long id) {
        Question question = question(id);
        question.restore();
        return response(question);
    }

    public QuestionResponse review(long id, QuestionReviewRequest request) {
        Question question = question(id);
        validateReview(question, request);
        question.review(request.rating());
        reviewLogs.save(new QuestionReviewLog(
                question,
                question.getUser(),
                request.rating(),
                trimToNull(request.selectedAnswer()),
                toJson(selectedAnswers(request)),
                trimToNull(request.userAnswer()),
                resolveCorrect(question, request)
        ));
        return response(question);
    }

    public void delete(long id) {
        question(id).delete();
    }

    private QuestionResponse create(QuestionRequest request, Scope scope) {
        ValidatedQuestion validated = validate(request);
        Question question = new Question(currentUser.user(), scope.topic(), scope.referenceNote(), scope.sourceType(),
                validated.questionText(), validated.answer());
        apply(question, validated, request);
        return response(questions.save(question));
    }

    private Scope resolveScope(User user, Long topicId, Long referenceNoteId, QuestionSourceType sourceType) {
        if (topicId == null) throw new IllegalArgumentException("Topic is required");
        LearningTopic topic = topic(topicId, user);
        Note referenceNote = referenceNoteId == null ? null : note(referenceNoteId, user);
        if (referenceNote != null && !referenceNote.getTopic().getId().equals(topic.getId())) {
            throw new IllegalArgumentException("Reference note must belong to the selected topic");
        }
        return new Scope(topic, referenceNote, sourceType == null ? QuestionSourceType.MANUAL : sourceType);
    }

    private Question question(long id) {
        return questions.findByIdAndUserAndDeletedFalse(id, currentUser.user())
                .orElseThrow(() -> new ResourceNotFoundException("Question not found"));
    }

    private LearningTopic topic(long topicId, User user) {
        return topics.findByIdAndUserAndDeletedFalse(topicId, user)
                .orElseThrow(() -> new ResourceNotFoundException("Topic not found"));
    }

    private Note note(long noteId, User user) {
        return notes.findByIdAndUserAndDeletedFalse(noteId, user)
                .orElseThrow(() -> new ResourceNotFoundException("Note not found"));
    }

    private void apply(Question question, ValidatedQuestion validated, QuestionRequest request) {
        question.update(
                validated.questionType(),
                validated.questionText(),
                validated.answer(),
                toJson(validated.options()),
                validated.choiceMode(),
                validated.correctAnswer(),
                toJson(validated.correctAnswers()),
                validated.sampleAnswer(),
                trimToNull(request.explanation()),
                toJson(validated.gradingCriteria()),
                toJson(validated.keyPoints()),
                toJson(validated.commonMistakes()),
                toJson(validated.relatedTopics()),
                toJson(validated.interviewTips()),
                validated.frontText(),
                validated.backText(),
                trimToNull(request.hint()),
                request.difficulty(),
                request.nextReviewDate()
        );
    }

    private ValidatedQuestion validate(QuestionRequest request) {
        if (request.questionType() == null) throw new IllegalArgumentException("Question type is required");
        if (request.difficulty() == null) throw new IllegalArgumentException("Difficulty is required");

        return switch (request.questionType()) {
            case MULTIPLE_CHOICE -> validateMultipleChoice(request);
            case ESSAY -> validateEssay(request);
            case FLASHCARD -> validateFlashcard(request);
        };
    }

    private ValidatedQuestion validateMultipleChoice(QuestionRequest request) {
        String questionText = required(request.questionText(), "Question text is required");
        List<String> options = cleanList(request.options());
        if (options.size() < 2) throw new IllegalArgumentException("Multiple choice questions require at least 2 options");
        ensureNoDuplicates(options, "questions.validation.duplicateOption");
        ChoiceMode choiceMode = request.choiceMode() == null ? ChoiceMode.SINGLE : request.choiceMode();
        List<String> correctAnswers = cleanList(request.correctAnswers());
        if (correctAnswers.isEmpty() && trimToNull(request.correctAnswer()) != null) correctAnswers = List.of(trimToNull(request.correctAnswer()));
        if (correctAnswers.isEmpty()) throw new IllegalArgumentException("questions.validation.correctAnswerRequired");
        ensureNoDuplicates(correctAnswers, "questions.validation.duplicateCorrectAnswer");
        Set<String> optionKeys = normalizedSet(options);
        if (correctAnswers.stream().map(this::key).anyMatch(answer -> !optionKeys.contains(answer))) {
            throw new IllegalArgumentException("questions.validation.correctAnswerNotInOptions");
        }
        if (choiceMode == ChoiceMode.SINGLE && correctAnswers.size() != 1) {
            throw new IllegalArgumentException("questions.validation.singleChoiceRequiresOneAnswer");
        }
        if (choiceMode == ChoiceMode.MULTIPLE && correctAnswers.size() < 2) {
            throw new IllegalArgumentException("questions.validation.multipleChoiceRequiresMultipleAnswers");
        }
        String correctAnswer = correctAnswers.get(0);
        return new ValidatedQuestion(QuestionType.MULTIPLE_CHOICE, questionText, correctAnswer, options,
                choiceMode, correctAnswer, correctAnswers, null, List.of(), List.of(), cleanList(request.commonMistakes()),
                cleanList(request.relatedTopics()), List.of(), null, null);
    }

    private ValidatedQuestion validateEssay(QuestionRequest request) {
        String questionText = required(request.questionText(), "Question text is required");
        String sampleAnswer = trimToNull(request.sampleAnswer());
        List<String> keyPoints = cleanList(request.keyPoints());
        if (keyPoints.isEmpty()) keyPoints = cleanList(request.gradingCriteria());
        return new ValidatedQuestion(QuestionType.ESSAY, questionText, sampleAnswer == null ? "" : sampleAnswer,
                List.of(), null, null, List.of(), sampleAnswer, keyPoints, keyPoints,
                cleanList(request.commonMistakes()), cleanList(request.relatedTopics()),
                cleanList(request.interviewTips()), null, null);
    }

    private ValidatedQuestion validateFlashcard(QuestionRequest request) {
        String frontText = required(request.frontText(), "Front text is required");
        String backText = required(request.backText(), "Back text is required");
        return new ValidatedQuestion(QuestionType.FLASHCARD,
                trimToNull(request.questionText()) == null ? frontText : trimToNull(request.questionText()),
                backText, List.of(), null, null, List.of(), null, List.of(), List.of(), List.of(),
                cleanList(request.relatedTopics()), cleanList(request.interviewTips()), frontText, backText);
    }

    private void validateReview(Question question, QuestionReviewRequest request) {
        if (request.rating() == null) throw new IllegalArgumentException("Rating is required");
        if (question.getReviewStatus() != QuestionReviewStatus.ACTIVE) {
            throw new IllegalArgumentException("Only active questions can be reviewed");
        }
        if (question.getQuestionType() == QuestionType.MULTIPLE_CHOICE) {
            List<String> selected = selectedAnswers(request);
            if (!selected.isEmpty() && !parseJson(question.getOptionsJson()).isEmpty()
                    && selected.stream().map(this::key).anyMatch(answer -> !normalizedSet(parseJson(question.getOptionsJson())).contains(answer))) {
                throw new IllegalArgumentException("Selected answer must be one of the options");
            }
        }
    }

    private Boolean resolveCorrect(Question question, QuestionReviewRequest request) {
        if (request.isCorrect() != null) return request.isCorrect();
        List<String> selected = selectedAnswers(request);
        if (question.getQuestionType() == QuestionType.MULTIPLE_CHOICE && !selected.isEmpty()) {
            return choiceEvaluator.evaluate(parseJson(question.getOptionsJson()), correctAnswers(question), selected).fullyCorrect();
        }
        return null;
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

    private List<String> cleanList(List<String> values) {
        if (values == null) return List.of();
        return values.stream().map(this::trimToNull).filter(Objects::nonNull).toList();
    }

    private List<String> selectedAnswers(QuestionReviewRequest request) {
        List<String> selected = cleanList(request.selectedAnswers());
        if (selected.isEmpty() && trimToNull(request.selectedAnswer()) != null) selected = List.of(trimToNull(request.selectedAnswer()));
        return selected;
    }

    private List<String> correctAnswers(Question question) {
        List<String> answers = parseJson(question.getCorrectAnswersJson());
        if (answers.isEmpty() && trimToNull(question.getCorrectAnswer()) != null) return List.of(trimToNull(question.getCorrectAnswer()));
        return answers;
    }

    private void ensureNoDuplicates(List<String> values, String message) {
        Set<String> keys = normalizedSet(values);
        if (keys.size() != values.size()) throw new IllegalArgumentException(message);
    }

    private Set<String> normalizedSet(List<String> values) {
        return values.stream().map(this::key).collect(java.util.stream.Collectors.toCollection(LinkedHashSet::new));
    }

    private String key(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }

    private String required(String value, String message) {
        String trimmed = trimToNull(value);
        if (trimmed == null) throw new IllegalArgumentException(message);
        return trimmed;
    }

    private String toJson(List<String> values) {
        if (values == null || values.isEmpty()) return null;
        try {
            return objectMapper.writeValueAsString(values);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Invalid question list field");
        }
    }

    private List<String> parseJson(String value) {
        if (value == null || value.isBlank()) return List.of();
        try {
            return objectMapper.readValue(value, new TypeReference<>() {});
        } catch (JsonProcessingException e) {
            return List.of();
        }
    }

    private String trimToNull(String value) {
        if (value == null || value.trim().isEmpty()) return null;
        return value.trim();
    }

    private record Scope(LearningTopic topic, Note referenceNote, QuestionSourceType sourceType) {}

    private record ValidatedQuestion(
            QuestionType questionType,
            String questionText,
            String answer,
            List<String> options,
            ChoiceMode choiceMode,
            String correctAnswer,
            List<String> correctAnswers,
            String sampleAnswer,
            List<String> gradingCriteria,
            List<String> keyPoints,
            List<String> commonMistakes,
            List<String> relatedTopics,
            List<String> interviewTips,
            String frontText,
            String backText
    ) {}
}
