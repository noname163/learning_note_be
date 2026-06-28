package com.learningnote.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "review_session_items")
public class ReviewSessionItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false)
    private ReviewSession session;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReviewSessionItemStatus status = ReviewSessionItemStatus.PENDING;

    @Column(nullable = false)
    private int position;

    @Column(name = "selected_answer")
    private String selectedAnswer;

    @Column(name = "user_answer")
    private String userAnswer;

    @Column(name = "is_correct")
    private Boolean correct;

    @Enumerated(EnumType.STRING)
    @Column(name = "review_result")
    private ReviewRating reviewResult;

    @Column(name = "answered_at")
    private java.time.OffsetDateTime answeredAt;

    @Column(name = "skipped_at")
    private java.time.OffsetDateTime skippedAt;

    protected ReviewSessionItem() {}

    public ReviewSessionItem(ReviewSession session, Question question, int position) {
        this.session = session;
        this.question = question;
        this.position = position;
    }

    public void answer(String selectedAnswer, String userAnswer, Boolean correct, ReviewRating reviewResult) {
        this.status = ReviewSessionItemStatus.ANSWERED;
        this.selectedAnswer = selectedAnswer;
        this.userAnswer = userAnswer;
        this.correct = correct;
        this.reviewResult = reviewResult;
        this.answeredAt = java.time.OffsetDateTime.now();
        this.skippedAt = null;
    }

    public void skip() {
        this.status = ReviewSessionItemStatus.SKIPPED;
        this.skippedAt = java.time.OffsetDateTime.now();
    }

    public void archive() {
        this.status = ReviewSessionItemStatus.ARCHIVED;
    }

    public Long getId() { return id; }
    public ReviewSession getSession() { return session; }
    public Question getQuestion() { return question; }
    public ReviewSessionItemStatus getStatus() { return status; }
    public int getPosition() { return position; }
    public String getSelectedAnswer() { return selectedAnswer; }
    public String getUserAnswer() { return userAnswer; }
    public Boolean getCorrect() { return correct; }
    public ReviewRating getReviewResult() { return reviewResult; }
    public java.time.OffsetDateTime getAnsweredAt() { return answeredAt; }
    public java.time.OffsetDateTime getSkippedAt() { return skippedAt; }
}
