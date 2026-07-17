package com.learningnote.api.dto;
import com.fasterxml.jackson.databind.JsonNode;
import com.learningnote.domain.TemplateType;
import jakarta.validation.constraints.*;
public record TemplateRequest(@NotNull TemplateType templateType,@NotBlank @Size(max=255) String name,String description,@Size(max=255) String titleTemplate,String contentTemplate,JsonNode defaultValues) {}
