package com.learningnote.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "notes")
public class Note extends BaseEntity {
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "topic_id", nullable = false)
    private LearningTopic topic;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String content = "";

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NoteDifficulty difficulty = NoteDifficulty.MEDIUM;

    @Column(name = "source_url")
    private String sourceUrl;

    private String summary;

    @Column(name = "is_deleted", nullable = false)
    private boolean deleted;

    @ManyToMany
    @JoinTable(
            name = "note_tags",
            joinColumns = @JoinColumn(name = "note_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id")
    )
    @OrderBy("name asc")
    private Set<Tag> tags = new LinkedHashSet<>();

    protected Note() {}

    public Note(User user, LearningTopic topic, String title) {
        this.user = user;
        this.topic = topic;
        this.title = title;
    }

    public void update(LearningTopic topic, String title, String content, NoteDifficulty difficulty, String sourceUrl, String summary) {
        this.topic = topic;
        this.title = title;
        this.content = content == null ? "" : content;
        this.difficulty = difficulty;
        this.sourceUrl = sourceUrl;
        this.summary = summary;
    }

    public void delete() {
        deleted = true;
    }

    public void setTags(Set<Tag> tags) {
        this.tags.clear();
        if (tags != null) this.tags.addAll(tags);
    }

    public void addTags(Set<Tag> tags) {
        if (tags != null) this.tags.addAll(tags);
    }

    public void removeTag(Tag tag) {
        this.tags.remove(tag);
    }

    public User getUser() { return user; }
    public LearningTopic getTopic() { return topic; }
    public String getTitle() { return title; }
    public String getContent() { return content; }
    public NoteDifficulty getDifficulty() { return difficulty; }
    public String getSourceUrl() { return sourceUrl; }
    public String getSummary() { return summary; }
    public boolean isDeleted() { return deleted; }
    public Set<Tag> getTags() { return tags; }
}
