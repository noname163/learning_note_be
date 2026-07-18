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

    @Column(name = "selected_answers_json")
    private String selectedAnswersJson;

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

    @Column(name = "answer_draft")
    private String answerDraft;

    @Column(name = "submitted_at")
    private java.time.OffsetDateTime submittedAt;

    @Column(name = "updated_at")
    private java.time.OffsetDateTime updatedAt;

    @Column(name = "answer_version", nullable = false)
    private int answerVersion = 1;

    protected ReviewSessionItem() {}

    public ReviewSessionItem(ReviewSession session, Question question, int position) {
        this.session = session;
        this.question = question;
        this.position = position;
    }

    public void answer(String selectedAnswer, String userAnswer, Boolean correct, ReviewRating reviewResult) {
        answer(selectedAnswer, null, userAnswer, correct, reviewResult);
    }

    public void answer(String selectedAnswer, String selectedAnswersJson, String userAnswer, Boolean correct, ReviewRating reviewResult) {
        this.status = ReviewSessionItemStatus.ANSWERED;
        this.selectedAnswer = selectedAnswer;
        this.selectedAnswersJson = selectedAnswersJson;
        this.userAnswer = userAnswer;
        this.correct = correct;
        this.reviewResult = reviewResult;
        this.answeredAt = java.time.OffsetDateTime.now();
        this.submittedAt = this.answeredAt;
        this.skippedAt = null;
        this.answerDraft = null;
        this.updatedAt = java.time.OffsetDateTime.now();
    }

    public void revise(String selectedAnswer, String userAnswer, Boolean correct, ReviewRating reviewResult) {
        revise(selectedAnswer, null, userAnswer, correct, reviewResult);
    }

    public void revise(String selectedAnswer, String selectedAnswersJson, String userAnswer, Boolean correct, ReviewRating reviewResult) {
        this.selectedAnswer = selectedAnswer;
        this.selectedAnswersJson = selectedAnswersJson;
        this.userAnswer = userAnswer;
        this.correct = correct;
        this.reviewResult = reviewResult;
        this.answerVersion++;
        this.updatedAt = java.time.OffsetDateTime.now();
    }

    public void draft(String selectedAnswer, String userAnswer, ReviewRating reviewResult) {
        draft(selectedAnswer, null, userAnswer, reviewResult);
    }

    public void draft(String selectedAnswer, String selectedAnswersJson, String userAnswer, ReviewRating reviewResult) {
        this.selectedAnswer = selectedAnswer;
        this.selectedAnswersJson = selectedAnswersJson;
        this.userAnswer = userAnswer;
        this.reviewResult = reviewResult;
        this.answerDraft = userAnswer != null ? userAnswer : selectedAnswer;
        if (this.status == ReviewSessionItemStatus.PENDING || this.status == ReviewSessionItemStatus.SKIPPED) {
            this.status = ReviewSessionItemStatus.DRAFT;
            this.skippedAt = null;
        }
        this.updatedAt = java.time.OffsetDateTime.now();
    }

    public void skip() {
        this.status = ReviewSessionItemStatus.SKIPPED;
        this.skippedAt = java.time.OffsetDateTime.now();
        this.updatedAt = java.time.OffsetDateTime.now();
    }

    public void archive() {
        this.status = ReviewSessionItemStatus.ARCHIVED;
        this.updatedAt = java.time.OffsetDateTime.now();
    }

    public Long getId() { return id; }
    public ReviewSession getSession() { return session; }
    public Question getQuestion() { return question; }
    public ReviewSessionItemStatus getStatus() { return status; }
    public int getPosition() { return position; }
    public String getSelectedAnswer() { return selectedAnswer; }
    public String getSelectedAnswersJson() { return selectedAnswersJson; }
    public String getUserAnswer() { return userAnswer; }
    public Boolean getCorrect() { return correct; }
    public ReviewRating getReviewResult() { return reviewResult; }
    public java.time.OffsetDateTime getAnsweredAt() { return answeredAt; }
    public java.time.OffsetDateTime getSkippedAt() { return skippedAt; }
    public String getAnswerDraft() { return answerDraft; }
    public java.time.OffsetDateTime getSubmittedAt() { return submittedAt; }
    public java.time.OffsetDateTime getUpdatedAt() { return updatedAt; }
    public int getAnswerVersion() { return answerVersion; }
}
