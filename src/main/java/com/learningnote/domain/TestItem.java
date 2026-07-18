package com.learningnote.domain;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "test_items")
public class TestItem extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "test_id", nullable = false)
    private LearningTest test;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;

    @Column(nullable = false)
    private int position;

    @Column(name = "user_answer")
    private String userAnswer;

    @Column(name = "selected_answer")
    private String selectedAnswer;

    @Column(name = "selected_answers_json")
    private String selectedAnswersJson;

    @Column(name = "is_correct")
    private Boolean correct;

    @Enumerated(EnumType.STRING)
    @Column(name = "self_rating")
    private SelfRating selfRating;

    private BigDecimal score;

    @Column(name = "reviewed_at")
    private OffsetDateTime reviewedAt;

    protected TestItem() {}

    public TestItem(LearningTest test, Question question, int position) {
        this.test = test;
        this.question = question;
        this.position = position;
    }

    public void answer(String selectedAnswer, String userAnswer, Boolean correct, SelfRating selfRating, BigDecimal score) {
        answer(selectedAnswer, null, userAnswer, correct, selfRating, score);
    }

    public void answer(String selectedAnswer, String selectedAnswersJson, String userAnswer, Boolean correct, SelfRating selfRating, BigDecimal score) {
        this.selectedAnswer = selectedAnswer;
        this.selectedAnswersJson = selectedAnswersJson;
        this.userAnswer = userAnswer;
        this.correct = correct;
        this.selfRating = selfRating;
        this.score = score;
        this.reviewedAt = OffsetDateTime.now();
    }

    public LearningTest getTest() { return test; }
    public Question getQuestion() { return question; }
    public int getPosition() { return position; }
    public String getUserAnswer() { return userAnswer; }
    public String getSelectedAnswer() { return selectedAnswer; }
    public String getSelectedAnswersJson() { return selectedAnswersJson; }
    public Boolean getCorrect() { return correct; }
    public SelfRating getSelfRating() { return selfRating; }
    public BigDecimal getScore() { return score; }
    public OffsetDateTime getReviewedAt() { return reviewedAt; }
}
