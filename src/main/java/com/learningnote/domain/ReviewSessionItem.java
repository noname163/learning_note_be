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

    protected ReviewSessionItem() {}

    public ReviewSessionItem(ReviewSession session, Question question, int position) {
        this.session = session;
        this.question = question;
        this.position = position;
    }

    public void complete() {
        status = ReviewSessionItemStatus.COMPLETED;
    }

    public Long getId() { return id; }
    public ReviewSession getSession() { return session; }
    public Question getQuestion() { return question; }
    public ReviewSessionItemStatus getStatus() { return status; }
    public int getPosition() { return position; }
}
