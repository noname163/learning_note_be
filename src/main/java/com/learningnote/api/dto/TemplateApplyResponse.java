package com.learningnote.api.dto;
import com.learningnote.domain.*;
import java.util.List;
public record TemplateApplyResponse(Long templateId,TemplateContentType contentType,TemplateEditorContext editorContext,String content,List<String> warnings) {}
