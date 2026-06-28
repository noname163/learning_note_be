package com.learningnote.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.OffsetDateTime;

@Entity
@Table(name = "questions")
public class Question extends BaseEntity {
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "note_id", nullable = false)
    private Note note;

    @Column(name = "question_text", nullable = false)
    private String questionText;

    @Column(nullable = false)
    private String answer;

    @Enumerated(EnumType.STRING)
    @Column(name = "question_type", nullable = false)
    private QuestionType questionType = QuestionType.FLASHCARD;

    @Column(name = "options_json")
    private String optionsJson;

    @Column(name = "correct_answer")
    private String correctAnswer;

    @Column(name = "sample_answer")
    private String sampleAnswer;

    private String explanation;

    @Column(name = "grading_criteria")
    private String gradingCriteria;

    @Column(name = "front_text")
    private String frontText;

    @Column(name = "back_text")
    private String backText;

    private String hint;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private QuestionDifficulty difficulty = QuestionDifficulty.MEDIUM;

    @Column(name = "next_review_date", nullable = false)
    private LocalDate nextReviewDate = LocalDate.now();

    @Column(name = "review_count", nullable = false)
    private int reviewCount;

    @Column(name = "last_reviewed_at")
    private OffsetDateTime lastReviewedAt;

    @Column(name = "is_deleted", nullable = false)
    private boolean deleted;

    protected Question() {}

    public Question(User user, Note note, String questionText, String answer) {
        this.user = user;
        this.note = note;
        this.questionText = questionText;
        this.answer = answer;
    }

    public void update(String questionText, String answer, String hint, QuestionDifficulty difficulty, LocalDate nextReviewDate) {
        this.questionText = questionText;
        this.answer = answer;
        this.hint = hint;
        this.difficulty = difficulty == null ? QuestionDifficulty.MEDIUM : difficulty;
        this.nextReviewDate = nextReviewDate == null ? LocalDate.now() : nextReviewDate;
    }

    public void update(QuestionType questionType, String questionText, String answer, String optionsJson,
                       String correctAnswer, String sampleAnswer, String explanation, String gradingCriteria,
                       String frontText, String backText, String hint, QuestionDifficulty difficulty,
                       LocalDate nextReviewDate) {
        this.questionType = questionType == null ? QuestionType.FLASHCARD : questionType;
        this.questionText = questionText;
        this.answer = answer;
        this.optionsJson = optionsJson;
        this.correctAnswer = correctAnswer;
        this.sampleAnswer = sampleAnswer;
        this.explanation = explanation;
        this.gradingCriteria = gradingCriteria;
        this.frontText = frontText;
        this.backText = backText;
        this.hint = hint;
        this.difficulty = difficulty == null ? QuestionDifficulty.MEDIUM : difficulty;
        this.nextReviewDate = nextReviewDate == null ? LocalDate.now() : nextReviewDate;
    }

    public void review(ReviewRating rating) {
        int days = switch (rating) {
            case AGAIN -> 0;
            case HARD -> 1;
            case GOOD -> 3;
            case EASY -> 7;
        };
        nextReviewDate = LocalDate.now().plusDays(days);
        reviewCount++;
        lastReviewedAt = OffsetDateTime.now();
    }

    public void delete() {
        deleted = true;
    }

    public User getUser() { return user; }
    public Note getNote() { return note; }
    public String getQuestionText() { return questionText; }
    public String getAnswer() { return answer; }
    public QuestionType getQuestionType() { return questionType; }
    public String getOptionsJson() { return optionsJson; }
    public String getCorrectAnswer() { return correctAnswer; }
    public String getSampleAnswer() { return sampleAnswer; }
    public String getExplanation() { return explanation; }
    public String getGradingCriteria() { return gradingCriteria; }
    public String getFrontText() { return frontText; }
    public String getBackText() { return backText; }
    public String getHint() { return hint; }
    public QuestionDifficulty getDifficulty() { return difficulty; }
    public LocalDate getNextReviewDate() { return nextReviewDate; }
    public int getReviewCount() { return reviewCount; }
    public OffsetDateTime getLastReviewedAt() { return lastReviewedAt; }
    public boolean isDeleted() { return deleted; }
}
