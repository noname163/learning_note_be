package com.learningnote.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.learningnote.api.dto.EditorContentConversionResponse;
import com.learningnote.domain.EditorType;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class EditorContentConversionService {
    private final ObjectMapper objectMapper;
    private final EditorContentSanitizationService sanitizer;

    public EditorContentConversionService(ObjectMapper objectMapper, EditorContentSanitizationService sanitizer) {
        this.objectMapper = objectMapper;
        this.sanitizer = sanitizer;
    }

    public EditorContentConversionResponse convert(EditorType sourceType, EditorType targetType, String content) {
        EditorType source = sourceType == null ? EditorType.MARKDOWN : sourceType;
        EditorType target = targetType == null ? EditorType.MARKDOWN : targetType;
        String sourceContent = sanitizer.validate(source, content);
        String text = source == EditorType.RICH_TEXT ? richTextToText(sourceContent) : sourceContent;
        String converted = target == EditorType.RICH_TEXT ? textToTiptapJson(text) : text;
        sanitizer.validate(target, converted);
        return new EditorContentConversionResponse(source, target, converted, List.of("editor.conversion.formattingMayBeLost"));
    }

    private String textToTiptapJson(String text) {
        try {
            var paragraphs = List.of(Map.of("type", "paragraph", "content", List.of(Map.of("type", "text", "text", text == null ? "" : text))));
            return objectMapper.writeValueAsString(Map.of("type", "doc", "content", paragraphs));
        } catch (Exception e) {
            throw new IllegalArgumentException("editor.errors.invalidTiptapDocument");
        }
    }

    private String richTextToText(String content) {
        try {
            return objectMapper.readTree(content).toString();
        } catch (Exception e) {
            return "";
        }
    }
}
