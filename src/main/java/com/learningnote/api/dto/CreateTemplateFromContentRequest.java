package com.learningnote.api.dto;
import com.learningnote.domain.*;
import jakarta.validation.constraints.*;
public record CreateTemplateFromContentRequest(@NotBlank @Size(max=255) String name,String description,@NotNull TemplateEditorContext editorContext,@NotNull TemplateContentType contentType,EditorType editorType,@NotBlank @Size(max=20000) String content) {}
