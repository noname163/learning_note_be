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
    @JoinColumn(name = "topic_id", nullable = false)
    private LearningTopic topic;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "note_id")
    private Note note;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reference_note_id")
    private Note referenceNote;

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

    @Enumerated(EnumType.STRING)
    @Column(name = "choice_mode")
    private ChoiceMode choiceMode;

    @Column(name = "correct_answers_json")
    private String correctAnswersJson;

    @Column(name = "sample_answer")
    private String sampleAnswer;

    private String explanation;

    @Column(name = "grading_criteria")
    private String gradingCriteria;

    @Column(name = "key_points_json")
    private String keyPointsJson;

    @Column(name = "common_mistakes_json")
    private String commonMistakesJson;

    @Column(name = "related_topics_json")
    private String relatedTopicsJson;

    @Column(name = "interview_tips_json")
    private String interviewTipsJson;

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

    @Enumerated(EnumType.STRING)
    @Column(name = "source_type", nullable = false)
    private QuestionSourceType sourceType = QuestionSourceType.MANUAL;

    @Enumerated(EnumType.STRING)
    @Column(name = "review_status", nullable = false)
    private QuestionReviewStatus reviewStatus = QuestionReviewStatus.ACTIVE;

    @Column(name = "archived_at")
    private OffsetDateTime archivedAt;

    @Column(name = "is_deleted", nullable = false)
    private boolean deleted;

    protected Question() {}

    public Question(User user, Note note, String questionText, String answer) {
        this.user = user;
        this.topic = note.getTopic();
        this.note = note;
        this.referenceNote = note;
        this.sourceType = QuestionSourceType.NOTE;
        this.questionText = questionText;
        this.answer = answer;
    }

    public Question(User user, LearningTopic topic, Note referenceNote, QuestionSourceType sourceType,
                    String questionText, String answer) {
        this.user = user;
        this.topic = topic;
        this.note = referenceNote;
        this.referenceNote = referenceNote;
        this.sourceType = sourceType == null ? QuestionSourceType.MANUAL : sourceType;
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
                       ChoiceMode choiceMode, String correctAnswer, String correctAnswersJson,
                       String sampleAnswer, String explanation, String gradingCriteria,
                       String keyPointsJson, String commonMistakesJson, String relatedTopicsJson,
                       String interviewTipsJson, String frontText, String backText, String hint, QuestionDifficulty difficulty,
                       LocalDate nextReviewDate) {
        this.questionType = questionType == null ? QuestionType.FLASHCARD : questionType;
        this.questionText = questionText;
        this.answer = answer;
        this.optionsJson = optionsJson;
        this.choiceMode = choiceMode;
        this.correctAnswer = correctAnswer;
        this.correctAnswersJson = correctAnswersJson;
        this.sampleAnswer = sampleAnswer;
        this.explanation = explanation;
        this.gradingCriteria = gradingCriteria;
        this.keyPointsJson = keyPointsJson;
        this.commonMistakesJson = commonMistakesJson;
        this.relatedTopicsJson = relatedTopicsJson;
        this.interviewTipsJson = interviewTipsJson;
        this.frontText = frontText;
        this.backText = backText;
        this.hint = hint;
        this.difficulty = difficulty == null ? QuestionDifficulty.MEDIUM : difficulty;
        this.nextReviewDate = nextReviewDate == null ? LocalDate.now() : nextReviewDate;
    }

    public void updateScope(LearningTopic topic, Note referenceNote, QuestionSourceType sourceType) {
        this.topic = topic;
        this.referenceNote = referenceNote;
        this.note = referenceNote;
        this.sourceType = sourceType == null ? QuestionSourceType.MANUAL : sourceType;
    }

    public void review(ReviewRating rating) {
        applyReviewSchedule(rating);
        reviewCount++;
    }

    public void applyReviewSchedule(ReviewRating rating) {
        int days = switch (rating) {
            case AGAIN -> 0;
            case HARD -> 1;
            case GOOD -> 3;
            case EASY -> 7;
        };
        nextReviewDate = LocalDate.now().plusDays(days);
        lastReviewedAt = OffsetDateTime.now();
    }

    public void delete() {
        deleted = true;
    }

    public void archive() {
        reviewStatus = QuestionReviewStatus.ARCHIVED;
        archivedAt = OffsetDateTime.now();
    }

    public void restore() {
        reviewStatus = QuestionReviewStatus.ACTIVE;
        archivedAt = null;
    }

    public User getUser() { return user; }
    public LearningTopic getTopic() { return topic; }
    public Note getNote() { return note; }
    public Note getReferenceNote() { return referenceNote; }
    public String getQuestionText() { return questionText; }
    public String getAnswer() { return answer; }
    public QuestionType getQuestionType() { return questionType; }
    public String getOptionsJson() { return optionsJson; }
    public String getCorrectAnswer() { return correctAnswer; }
    public ChoiceMode getChoiceMode() { return choiceMode; }
    public String getCorrectAnswersJson() { return correctAnswersJson; }
    public String getSampleAnswer() { return sampleAnswer; }
    public String getExplanation() { return explanation; }
    public String getGradingCriteria() { return gradingCriteria; }
    public String getKeyPointsJson() { return keyPointsJson; }
    public String getCommonMistakesJson() { return commonMistakesJson; }
    public String getRelatedTopicsJson() { return relatedTopicsJson; }
    public String getInterviewTipsJson() { return interviewTipsJson; }
    public String getFrontText() { return frontText; }
    public String getBackText() { return backText; }
    public String getHint() { return hint; }
    public QuestionDifficulty getDifficulty() { return difficulty; }
    public LocalDate getNextReviewDate() { return nextReviewDate; }
    public int getReviewCount() { return reviewCount; }
    public OffsetDateTime getLastReviewedAt() { return lastReviewedAt; }
    public QuestionSourceType getSourceType() { return sourceType; }
    public QuestionReviewStatus getReviewStatus() { return reviewStatus; }
    public OffsetDateTime getArchivedAt() { return archivedAt; }
    public boolean isDeleted() { return deleted; }
}
