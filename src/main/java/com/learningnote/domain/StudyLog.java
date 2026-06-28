package com.learningnote.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "study_logs")
public class StudyLog extends BaseEntity {
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "study_plan_id")
    private StudyPlan studyPlan;

    @Column(name = "log_date", nullable = false)
    private LocalDate logDate;

    @Column(name = "learned_minutes", nullable = false)
    private Integer learnedMinutes;

    private String content;

    @Column(nullable = false)
    private Integer confidence;

    protected StudyLog() {}

    public StudyLog(User user) {
        this.user = user;
    }

    public void update(StudyPlan studyPlan, LocalDate logDate, Integer learnedMinutes, String content, Integer confidence) {
        this.studyPlan = studyPlan;
        this.logDate = logDate;
        this.learnedMinutes = learnedMinutes;
        this.content = content;
        this.confidence = confidence;
    }

    public User getUser() { return user; }
    public StudyPlan getStudyPlan() { return studyPlan; }
    public LocalDate getLogDate() { return logDate; }
    public Integer getLearnedMinutes() { return learnedMinutes; }
    public String getContent() { return content; }
    public Integer getConfidence() { return confidence; }
}
