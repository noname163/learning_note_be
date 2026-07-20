package com.learningnote.api.dto;
import com.learningnote.domain.*;
import java.time.OffsetDateTime;
public record TemplateResponse(Long id,TemplateScope scope,TemplateStatus status,String name,String description,TemplateContentType contentType,EditorType editorType,TemplateEditorContext editorContext,String content,boolean isDefault,long usageCount,OffsetDateTime lastUsedAt,OffsetDateTime createdAt,OffsetDateTime updatedAt){ }
