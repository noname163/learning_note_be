package com.learningnote.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(name = "skill_items")
public class SkillItem extends BaseEntity {
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private String name;

    private String category;

    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SkillLevel level = SkillLevel.BEGINNER;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SkillStatus status = SkillStatus.TODO;

    @Column(name = "proof_question")
    private String proofQuestion;

    @Column(name = "proof_answer")
    private String proofAnswer;

    private Integer confidence;

    @Column(name = "is_deleted", nullable = false)
    private boolean deleted;

    protected SkillItem() {}

    public SkillItem(User user, String name) {
        this.user = user;
        this.name = name;
    }

    public void update(String name, String category, String description, SkillLevel level, SkillStatus status,
            String proofQuestion, String proofAnswer, Integer confidence) {
        this.name = name;
        this.category = category;
        this.description = description;
        this.level = level;
        this.status = status;
        this.proofQuestion = proofQuestion;
        this.proofAnswer = proofAnswer;
        this.confidence = confidence;
    }

    public User getUser() { return user; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }
    public SkillLevel getLevel() { return level; }
    public SkillStatus getStatus() { return status; }
    public String getProofQuestion() { return proofQuestion; }
    public String getProofAnswer() { return proofAnswer; }
    public Integer getConfidence() { return confidence; }
    public boolean isDeleted() { return deleted; }
    public void delete() { deleted = true; }
}
