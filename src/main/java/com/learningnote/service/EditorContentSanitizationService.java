package com.learningnote.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.learningnote.domain.EditorType;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
public class EditorContentSanitizationService {
    private static final int MAX_CONTENT_LENGTH = 50_000;
    private static final Set<String> ALLOWED_TIPTAP_NODES = Set.of(
            "doc", "paragraph", "text", "heading", "bulletList", "orderedList", "listItem",
            "taskList", "taskItem", "blockquote", "codeBlock", "horizontalRule", "hardBreak",
            "table", "tableRow", "tableHeader", "tableCell", "image"
    );
    private final ObjectMapper objectMapper;

    public EditorContentSanitizationService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public String validate(EditorType editorType, String content) {
        String safe = content == null ? "" : content;
        if (safe.length() > MAX_CONTENT_LENGTH) throw new IllegalArgumentException("editor.errors.contentTooLong");
        EditorType type = editorType == null ? EditorType.MARKDOWN : editorType;
        if (type == EditorType.RICH_TEXT) validateTiptapJson(safe);
        if (type == EditorType.PLAIN_TEXT && safe.chars().anyMatch(ch -> Character.isISOControl(ch) && ch != '\n' && ch != '\r' && ch != '\t')) {
            throw new IllegalArgumentException("editor.errors.invalidPlainText");
        }
        return safe;
    }

    private void validateTiptapJson(String content) {
        try {
            JsonNode root = objectMapper.readTree(content == null || content.isBlank() ? "{\"type\":\"doc\",\"content\":[{\"type\":\"paragraph\"}]}" : content);
            validateNode(root);
        } catch (Exception e) {
            throw new IllegalArgumentException("editor.errors.invalidTiptapDocument");
        }
    }

    private void validateNode(JsonNode node) {
        if (!node.isObject()) throw new IllegalArgumentException("editor.errors.invalidTiptapDocument");
        String type = node.path("type").asText("");
        if (!ALLOWED_TIPTAP_NODES.contains(type)) throw new IllegalArgumentException("editor.errors.disallowedTiptapNode");
        JsonNode attrs = node.path("attrs");
        if (attrs.isObject()) {
            attrs.fields().forEachRemaining(entry -> {
                String value = entry.getValue().asText("").trim().toLowerCase();
                if (entry.getKey().toLowerCase().startsWith("on") || value.startsWith("javascript:")) {
                    throw new IllegalArgumentException("editor.errors.unsafeContent");
                }
            });
        }
        JsonNode children = node.path("content");
        if (children.isArray()) children.forEach(this::validateNode);
    }
}
