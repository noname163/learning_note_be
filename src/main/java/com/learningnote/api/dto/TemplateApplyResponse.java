package com.learningnote.api.dto;
import com.fasterxml.jackson.databind.JsonNode;
import com.learningnote.domain.TemplateType;
import java.util.List;
public record TemplateApplyResponse(Long templateId,TemplateType templateType,String title,String content,JsonNode defaultValues,List<String> warnings) {}
