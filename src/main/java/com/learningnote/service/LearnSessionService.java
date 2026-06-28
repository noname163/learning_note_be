package com.learningnote.service;

import com.learningnote.api.ResourceNotFoundException;
import com.learningnote.api.dto.LearnSessionAnswerRequest;
import com.learningnote.api.dto.LearnSessionRequest;
import com.learningnote.api.dto.QuestionResponse;
import com.learningnote.api.dto.ReviewSessionResponse;
import com.learningnote.domain.LearnMode;
import com.learningnote.domain.LearningTopic;
import com.learningnote.domain.PracticeOrder;
import com.learningnote.domain.Question;
import com.learningnote.domain.QuestionReviewLog;
import com.learningnote.domain.QuestionReviewStatus;
import com.learningnote.domain.QuestionType;
import com.learningnote.domain.ReviewSession;
import com.learningnote.domain.ReviewSessionItem;
import com.learningnote.domain.ReviewSessionItemStatus;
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
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;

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

    public LearnSessionService(CurrentUserService currentUser, TopicRepository topics, NoteRepository notes,
                               QuestionRepository questions, ReviewSessionRepository sessions,
                               ReviewSessionItemRepository items, QuestionReviewLogRepository reviewLogs) {
        this.currentUser = currentUser;
        this.topics = topics;
        this.notes = notes;
        this.questions = questions;
        this.sessions = sessions;
        this.items = items;
        this.reviewLogs = reviewLogs;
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
        return ReviewSessionResponse.from(session(user, session.getId()));
    }

    public ReviewSessionResponse get(long sessionId) {
        return ReviewSessionResponse.from(session(currentUser.user(), sessionId));
    }

    public QuestionResponse answer(long sessionId, long questionId, LearnSessionAnswerRequest request) {
        User user = currentUser.user();
        ReviewSession session = session(user, sessionId);
        ReviewSessionItem item = items.findBySessionAndQuestionId(session, questionId)
                .orElseThrow(() -> new ResourceNotFoundException("Session item not found"));
        Question question = item.getQuestion();
        if (question.getReviewStatus() != QuestionReviewStatus.ACTIVE) {
            throw new IllegalArgumentException("Only active questions can be reviewed");
        }
        if (request.rating() == null) throw new IllegalArgumentException("Rating is required");
        Boolean correct = resolveCorrect(question, request);
        if (session.isApplySpacedRepetition()) question.review(request.rating());
        reviewLogs.save(new QuestionReviewLog(question, user, session, request.rating(),
                trimToNull(request.selectedAnswer()), trimToNull(request.userAnswer()), correct));
        if (item.getStatus() != ReviewSessionItemStatus.COMPLETED) {
            item.complete();
            session.markCompleted();
        }
        return QuestionResponse.from(question);
    }

    public ReviewSessionResponse finish(long sessionId) {
        ReviewSession session = session(currentUser.user(), sessionId);
        session.finish();
        return ReviewSessionResponse.from(session);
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

    private LearningTopic topic(long topicId, User user) {
        return topics.findByIdAndUserAndDeletedFalse(topicId, user)
                .orElseThrow(() -> new ResourceNotFoundException("Topic not found"));
    }

    private Boolean resolveCorrect(Question question, LearnSessionAnswerRequest request) {
        if (request.isCorrect() != null) return request.isCorrect();
        if (question.getQuestionType() == QuestionType.MULTIPLE_CHOICE && trimToNull(request.selectedAnswer()) != null) {
            return Objects.equals(trimToNull(request.selectedAnswer()), question.getCorrectAnswer());
        }
        return null;
    }

    private String trimToNull(String value) {
        if (value == null || value.trim().isEmpty()) return null;
        return value.trim();
    }
}
