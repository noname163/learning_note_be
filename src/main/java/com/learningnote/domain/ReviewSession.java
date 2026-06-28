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

    @Column(name = "started_at", nullable = false)
    private OffsetDateTime startedAt = OffsetDateTime.now();

    @Column(name = "finished_at")
    private OffsetDateTime finishedAt;

    @Column(name = "total_questions", nullable = false)
    private int totalQuestions;

    @Column(name = "completed_questions", nullable = false)
    private int completedQuestions;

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

    public void markCompleted() {
        completedQuestions++;
    }

    public void finish() {
        finishedAt = OffsetDateTime.now();
    }

    public User getUser() { return user; }
    public LearningTopic getTopic() { return topic; }
    public LearnMode getMode() { return mode; }
    public OffsetDateTime getStartedAt() { return startedAt; }
    public OffsetDateTime getFinishedAt() { return finishedAt; }
    public int getTotalQuestions() { return totalQuestions; }
    public int getCompletedQuestions() { return completedQuestions; }
    public boolean isApplySpacedRepetition() { return applySpacedRepetition; }
    public List<ReviewSessionItem> getItems() { return items; }
}
