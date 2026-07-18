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

import java.time.OffsetDateTime;

@Entity
@Table(name = "question_review_logs")
public class QuestionReviewLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id")
    private ReviewSession session;

    @Enumerated(EnumType.STRING)
    @Column(name = "review_result", nullable = false)
    private ReviewRating reviewResult;

    @Column(name = "selected_answer")
    private String selectedAnswer;

    @Column(name = "selected_answers_json")
    private String selectedAnswersJson;

    @Column(name = "user_answer")
    private String userAnswer;

    @Column(name = "is_correct")
    private Boolean correct;

    @Column(name = "reviewed_at", nullable = false)
    private OffsetDateTime reviewedAt;

    @Column(name = "is_revision", nullable = false)
    private boolean revision;

    @Column(name = "answer_version", nullable = false)
    private int answerVersion = 1;

    protected QuestionReviewLog() {}

    public QuestionReviewLog(Question question, User user, ReviewRating reviewResult,
                             String selectedAnswer, String userAnswer, Boolean correct) {
        this(question, user, null, reviewResult, selectedAnswer, userAnswer, correct);
    }

    public QuestionReviewLog(Question question, User user, ReviewRating reviewResult,
                             String selectedAnswer, String selectedAnswersJson, String userAnswer, Boolean correct) {
        this(question, user, null, reviewResult, selectedAnswer, selectedAnswersJson, userAnswer, correct);
    }

    public QuestionReviewLog(Question question, User user, ReviewSession session, ReviewRating reviewResult,
                             String selectedAnswer, String userAnswer, Boolean correct) {
        this(question, user, session, reviewResult, selectedAnswer, userAnswer, correct, false, 1);
    }

    public QuestionReviewLog(Question question, User user, ReviewSession session, ReviewRating reviewResult,
                             String selectedAnswer, String selectedAnswersJson, String userAnswer, Boolean correct) {
        this(question, user, session, reviewResult, selectedAnswer, selectedAnswersJson, userAnswer, correct, false, 1);
    }

    public QuestionReviewLog(Question question, User user, ReviewSession session, ReviewRating reviewResult,
                             String selectedAnswer, String userAnswer, Boolean correct,
                             boolean revision, int answerVersion) {
        this(question, user, session, reviewResult, selectedAnswer, null, userAnswer, correct, revision, answerVersion);
    }

    public QuestionReviewLog(Question question, User user, ReviewSession session, ReviewRating reviewResult,
                             String selectedAnswer, String selectedAnswersJson, String userAnswer, Boolean correct,
                             boolean revision, int answerVersion) {
        this.question = question;
        this.user = user;
        this.session = session;
        this.reviewResult = reviewResult;
        this.selectedAnswer = selectedAnswer;
        this.selectedAnswersJson = selectedAnswersJson;
        this.userAnswer = userAnswer;
        this.correct = correct;
        this.revision = revision;
        this.answerVersion = answerVersion;
        this.reviewedAt = OffsetDateTime.now();
    }
}
