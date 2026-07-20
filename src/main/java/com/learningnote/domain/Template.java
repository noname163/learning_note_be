package com.learningnote.domain;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "content_templates")
public class Template extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "user_id") private User user;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private TemplateScope scope;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private TemplateStatus status = TemplateStatus.ACTIVE;
    @Enumerated(EnumType.STRING) @Column(name = "content_type", nullable = false) private TemplateContentType contentType = TemplateContentType.MARKDOWN;
    @Enumerated(EnumType.STRING) @Column(name = "editor_type", nullable = false) private EditorType editorType = EditorType.MARKDOWN;
    @Enumerated(EnumType.STRING) @Column(name = "editor_context", nullable = false) private TemplateEditorContext editorContext = TemplateEditorContext.GENERIC;
    @Column(nullable = false) private String name;
    private String description;
    @Column(nullable = false) private String content;
    @Column(name = "is_default", nullable = false) private boolean defaultTemplate;
    @Column(name = "usage_count", nullable = false) private long usageCount;
    @Column(name = "last_used_at") private OffsetDateTime lastUsedAt;
    @Column(name = "archived_at") private OffsetDateTime archivedAt;

    protected Template() {}
    public Template(User user, TemplateEditorContext editorContext, String name) { this.user=user; this.editorContext=editorContext; this.name=name; this.scope=TemplateScope.USER; }
    public void update(String name,String description,TemplateContentType contentType,TemplateEditorContext editorContext,String content){update(name,description,contentType,EditorType.MARKDOWN,editorContext,content);}
    public void update(String name,String description,TemplateContentType contentType,EditorType editorType,TemplateEditorContext editorContext,String content){this.name=name;this.description=description;this.contentType=contentType;this.editorType=editorType==null?EditorType.MARKDOWN:editorType;this.editorContext=editorContext;this.content=content;}
    public void archive(){status=TemplateStatus.ARCHIVED;archivedAt=OffsetDateTime.now();defaultTemplate=false;}
    public void restore(){status=TemplateStatus.ACTIVE;archivedAt=null;}
    public void setDefaultTemplate(boolean value){defaultTemplate=value;}
    public void used(){usageCount++;lastUsedAt=OffsetDateTime.now();}
    public User getUser(){return user;} public TemplateScope getScope(){return scope;} public TemplateStatus getStatus(){return status;} public TemplateContentType getContentType(){return contentType;} public EditorType getEditorType(){return editorType;} public TemplateEditorContext getEditorContext(){return editorContext;} public String getName(){return name;} public String getDescription(){return description;} public String getContent(){return content;} public boolean isDefaultTemplate(){return defaultTemplate;} public long getUsageCount(){return usageCount;} public OffsetDateTime getLastUsedAt(){return lastUsedAt;} public OffsetDateTime getArchivedAt(){return archivedAt;}
}
