package com.learningnote.domain;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "templates")
public class Template extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "user_id") private User user;
    @Enumerated(EnumType.STRING) @Column(name = "template_type", nullable = false) private TemplateType type;
    @Enumerated(EnumType.STRING) @Column(name = "template_scope", nullable = false) private TemplateScope scope;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private TemplateStatus status = TemplateStatus.ACTIVE;
    @Column(nullable = false) private String name;
    private String description;
    @Column(name = "title_template") private String titleTemplate;
    @Column(name = "content_template") private String contentTemplate;
    @Column(name = "default_values_json", nullable = false) private String defaultValuesJson = "{}";
    @Column(name = "is_default", nullable = false) private boolean defaultTemplate;
    @Column(name = "usage_count", nullable = false) private long usageCount;
    @Column(name = "last_used_at") private OffsetDateTime lastUsedAt;
    @Column(name = "archived_at") private OffsetDateTime archivedAt;

    protected Template() {}
    public Template(User user, TemplateType type, String name) { this.user=user; this.type=type; this.name=name; this.scope=TemplateScope.USER; }
    public void update(String name,String description,String title,String content,String defaults){this.name=name;this.description=description;this.titleTemplate=title;this.contentTemplate=content;this.defaultValuesJson=defaults;}
    public void archive(){status=TemplateStatus.ARCHIVED;archivedAt=OffsetDateTime.now();defaultTemplate=false;}
    public void restore(){status=TemplateStatus.ACTIVE;archivedAt=null;}
    public void setDefaultTemplate(boolean value){defaultTemplate=value;}
    public void used(){usageCount++;lastUsedAt=OffsetDateTime.now();}
    public User getUser(){return user;} public TemplateType getType(){return type;} public TemplateScope getScope(){return scope;} public TemplateStatus getStatus(){return status;} public String getName(){return name;} public String getDescription(){return description;} public String getTitleTemplate(){return titleTemplate;} public String getContentTemplate(){return contentTemplate;} public String getDefaultValuesJson(){return defaultValuesJson;} public boolean isDefaultTemplate(){return defaultTemplate;} public long getUsageCount(){return usageCount;} public OffsetDateTime getLastUsedAt(){return lastUsedAt;} public OffsetDateTime getArchivedAt(){return archivedAt;}
}
