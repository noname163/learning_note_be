package com.learningnote.api.dto;
import com.learningnote.domain.*;
import jakarta.validation.constraints.*;
public record TemplateRequest(@NotBlank @Size(max=255) String name,String description,@NotNull TemplateContentType contentType,EditorType editorType,@NotNull TemplateEditorContext editorContext,@NotBlank @Size(max=50000) String content,Boolean isDefault) {}
