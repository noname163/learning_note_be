package com.learningnote.api.dto;
import com.fasterxml.jackson.databind.JsonNode;
import com.learningnote.domain.*;
import java.time.OffsetDateTime;
public record TemplateResponse(Long id,TemplateType templateType,TemplateScope templateScope,TemplateStatus status,String name,String description,String titleTemplate,String contentTemplate,JsonNode defaultValues,boolean isDefault,long usageCount,OffsetDateTime lastUsedAt,OffsetDateTime createdAt,OffsetDateTime updatedAt){ }
