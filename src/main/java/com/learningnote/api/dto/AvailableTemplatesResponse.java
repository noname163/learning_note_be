package com.learningnote.api.dto;
import com.learningnote.domain.TemplateEditorContext;
import java.util.List;
public record AvailableTemplatesResponse(TemplateEditorContext editorContext, List<TemplateResponse> templates) {}
