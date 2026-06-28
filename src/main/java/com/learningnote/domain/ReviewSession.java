package com.learningnote.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "review_sessions")
public class ReviewSession extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "topic_id")
    private LearningTopic topic;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LearnMode mode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReviewSessionStatus status = ReviewSessionStatus.CREATED;

    @Column(name = "started_at")
    private OffsetDateTime startedAt;

    @Column(name = "paused_at")
    private OffsetDateTime pausedAt;

    @Column(name = "finished_at")
    private OffsetDateTime finishedAt;

    @Column(name = "total_questions", nullable = false)
    private int totalQuestions;

    @Column(name = "answered_questions", nullable = false)
    private int answeredQuestions;

    @Column(name = "skipped_questions", nullable = false)
    private int skippedQuestions;

    @Column(name = "correct_questions", nullable = false)
    private int correctQuestions;

    @Column(name = "wrong_questions", nullable = false)
    private int wrongQuestions;

    @Column(name = "current_position", nullable = false)
    private int currentPosition = 1;

    @Column(name = "apply_spaced_repetition", nullable = false)
    private boolean applySpacedRepetition = true;

    @OneToMany(mappedBy = "session")
    @OrderBy("position asc")
    private List<ReviewSessionItem> items = new ArrayList<>();

    protected ReviewSession() {}

    public ReviewSession(User user, LearningTopic topic, LearnMode mode, int totalQuestions, boolean applySpacedRepetition) {
        this.user = user;
        this.topic = topic;
        this.mode = mode;
        this.totalQuestions = totalQuestions;
        this.applySpacedRepetition = applySpacedRepetition;
    }

    public void start() {
        if (status == ReviewSessionStatus.FINISHED || status == ReviewSessionStatus.CANCELLED) {
            throw new IllegalStateException("Session is already closed");
        }
        status = ReviewSessionStatus.IN_PROGRESS;
        if (startedAt == null) startedAt = OffsetDateTime.now();
        pausedAt = null;
    }

    public void pause() {
        if (status != ReviewSessionStatus.IN_PROGRESS) throw new IllegalStateException("Only in-progress sessions can be paused");
        status = ReviewSessionStatus.PAUSED;
        pausedAt = OffsetDateTime.now();
    }

    public void resume() {
        if (status != ReviewSessionStatus.PAUSED && status != ReviewSessionStatus.CREATED) {
            throw new IllegalStateException("Only paused sessions can be resumed");
        }
        start();
    }

    public void markAnswered(Boolean correct) {
        answeredQuestions++;
        if (Boolean.TRUE.equals(correct)) correctQuestions++;
        if (Boolean.FALSE.equals(correct)) wrongQuestions++;
    }

    public void markSkipped() {
        skippedQuestions++;
    }

    public void undoSkipped() {
        if (skippedQuestions > 0) skippedQuestions--;
    }

    public void moveTo(int position) {
        if (position < 1 || position > Math.max(1, totalQuestions)) throw new IllegalArgumentException("Invalid session position");
        currentPosition = position;
    }

    public void recalculateProgress() {
        answeredQuestions = 0;
        skippedQuestions = 0;
        correctQuestions = 0;
        wrongQuestions = 0;
        for (ReviewSessionItem item : items) {
            if (item.getStatus() == ReviewSessionItemStatus.ANSWERED) {
                answeredQuestions++;
                if (Boolean.TRUE.equals(item.getCorrect())) correctQuestions++;
                if (Boolean.FALSE.equals(item.getCorrect())) wrongQuestions++;
            } else if (item.getStatus() == ReviewSessionItemStatus.SKIPPED) {
                skippedQuestions++;
            }
        }
    }

    public void finish() {
        if (status == ReviewSessionStatus.CANCELLED) throw new IllegalStateException("Cancelled sessions cannot be finished");
        if (startedAt == null) startedAt = OffsetDateTime.now();
        status = ReviewSessionStatus.FINISHED;
        finishedAt = OffsetDateTime.now();
        pausedAt = null;
    }

    public void cancel() {
        status = ReviewSessionStatus.CANCELLED;
        pausedAt = null;
    }

    public User getUser() { return user; }
    public LearningTopic getTopic() { return topic; }
    public LearnMode getMode() { return mode; }
    public ReviewSessionStatus getStatus() { return status; }
    public OffsetDateTime getStartedAt() { return startedAt; }
    public OffsetDateTime getPausedAt() { return pausedAt; }
    public OffsetDateTime getFinishedAt() { return finishedAt; }
    public int getTotalQuestions() { return totalQuestions; }
    public int getAnsweredQuestions() { return answeredQuestions; }
    public int getSkippedQuestions() { return skippedQuestions; }
    public int getCorrectQuestions() { return correctQuestions; }
    public int getWrongQuestions() { return wrongQuestions; }
    public int getCurrentPosition() { return currentPosition; }
    public int getCompletedQuestions() { return answeredQuestions + skippedQuestions; }
    public boolean isApplySpacedRepetition() { return applySpacedRepetition; }
    public List<ReviewSessionItem> getItems() { return items; }
}
