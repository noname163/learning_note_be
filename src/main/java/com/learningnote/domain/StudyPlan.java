package com.learningnote.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "study_plans")
public class StudyPlan extends BaseEntity {
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private String title;

    private String goal;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(name = "daily_target_minutes", nullable = false)
    private Integer dailyTargetMinutes = 30;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StudyPlanStatus status = StudyPlanStatus.PLANNED;

    @Column(name = "is_deleted", nullable = false)
    private boolean deleted;

    protected StudyPlan() {}

    public StudyPlan(User user, String title) {
        this.user = user;
        this.title = title;
    }

    public void update(String title, String goal, LocalDate startDate, LocalDate endDate,
            Integer dailyTargetMinutes, StudyPlanStatus status) {
        this.title = title;
        this.goal = goal;
        this.startDate = startDate;
        this.endDate = endDate;
        this.dailyTargetMinutes = dailyTargetMinutes;
        this.status = status;
    }

    public User getUser() { return user; }
    public String getTitle() { return title; }
    public String getGoal() { return goal; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public Integer getDailyTargetMinutes() { return dailyTargetMinutes; }
    public StudyPlanStatus getStatus() { return status; }
    public boolean isDeleted() { return deleted; }
    public void delete() { deleted = true; }
}
