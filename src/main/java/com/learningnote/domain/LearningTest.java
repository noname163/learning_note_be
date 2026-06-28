package com.learningnote.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "tests")
public class LearningTest extends BaseEntity {
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "topic_id", nullable = false)
    private LearningTopic topic;

    @Column(nullable = false)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(name = "test_mode", nullable = false)
    private TestMode testMode = TestMode.PRACTICE_TEST;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TestStatus status = TestStatus.CREATED;

    @Column(name = "total_questions", nullable = false)
    private int totalQuestions;

    @Column(name = "time_limit_minutes")
    private Integer timeLimitMinutes;

    @Column(name = "allow_hint", nullable = false)
    private boolean allowHint;

    @Column(name = "started_at")
    private OffsetDateTime startedAt;

    @Column(name = "submitted_at")
    private OffsetDateTime submittedAt;

    private BigDecimal score;

    @OneToMany(mappedBy = "test", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("position asc")
    private List<TestItem> items = new ArrayList<>();

    protected LearningTest() {}

    public LearningTest(User user, LearningTopic topic, String title, TestMode testMode,
                        int totalQuestions, Integer timeLimitMinutes, boolean allowHint) {
        this.user = user;
        this.topic = topic;
        this.title = title;
        this.testMode = testMode == null ? TestMode.PRACTICE_TEST : testMode;
        this.totalQuestions = totalQuestions;
        this.timeLimitMinutes = timeLimitMinutes;
        this.allowHint = allowHint;
    }

    public void start() {
        if (status == TestStatus.SUBMITTED || status == TestStatus.CANCELLED) {
            throw new IllegalArgumentException("Test cannot be started");
        }
        status = TestStatus.IN_PROGRESS;
        if (startedAt == null) startedAt = OffsetDateTime.now();
    }

    public void submit(BigDecimal score) {
        status = TestStatus.SUBMITTED;
        this.score = score;
        submittedAt = OffsetDateTime.now();
        if (startedAt == null) startedAt = submittedAt;
    }

    public void cancel() {
        if (status == TestStatus.SUBMITTED) throw new IllegalArgumentException("Submitted tests cannot be deleted");
        status = TestStatus.CANCELLED;
    }

    public User getUser() { return user; }
    public LearningTopic getTopic() { return topic; }
    public String getTitle() { return title; }
    public TestMode getTestMode() { return testMode; }
    public TestStatus getStatus() { return status; }
    public int getTotalQuestions() { return totalQuestions; }
    public Integer getTimeLimitMinutes() { return timeLimitMinutes; }
    public boolean isAllowHint() { return allowHint; }
    public OffsetDateTime getStartedAt() { return startedAt; }
    public OffsetDateTime getSubmittedAt() { return submittedAt; }
    public BigDecimal getScore() { return score; }
    public List<TestItem> getItems() { return items; }
}
