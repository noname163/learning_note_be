package com.learningnote.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "learning_topics")
public class LearningTopic extends BaseEntity {
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private String title;

    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TopicPriority priority = TopicPriority.MEDIUM;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TopicStatus status = TopicStatus.NOT_STARTED;

    @Column(name = "target_date")
    private LocalDate targetDate;

    @Column(name = "is_deleted", nullable = false)
    private boolean deleted;

    protected LearningTopic() {}

    public LearningTopic(User user, String title) {
        this.user = user;
        this.title = title;
    }

    public void update(String title, String description, TopicPriority priority, TopicStatus status, LocalDate targetDate) {
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.status = status;
        this.targetDate = targetDate;
    }

    public User getUser() { return user; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public TopicPriority getPriority() { return priority; }
    public TopicStatus getStatus() { return status; }
    public LocalDate getTargetDate() { return targetDate; }
    public boolean isDeleted() { return deleted; }
    public void delete() { deleted = true; }
}
