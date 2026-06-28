package com.learningnote.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(name = "tags", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "name"}))
public class Tag extends BaseEntity {
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = 60)
    private String name;

    protected Tag() {}

    public Tag(User user, String name) {
        this.user = user;
        this.name = name;
    }

    public void update(String name) {
        this.name = name;
    }

    public User getUser() { return user; }
    public String getName() { return name; }
}
