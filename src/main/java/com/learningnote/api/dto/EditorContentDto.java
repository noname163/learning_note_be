package com.learningnote.api.dto;

import com.learningnote.domain.ContentFormat;
import com.learningnote.domain.EditorType;

public record EditorContentDto(
        EditorType editorType,
        ContentFormat contentFormat,
        String content
) {
    public static EditorContentDto markdown(String content) {
        return new EditorContentDto(EditorType.MARKDOWN, ContentFormat.MARKDOWN, content);
    }
}
