package com.learningnote.api.dto;

import java.util.List;

public record QuestionImportPreviewResponse(
        int totalRows,
        int validRows,
        int invalidRows,
        List<QuestionImportItemDto> items
) {
    public static QuestionImportPreviewResponse from(List<QuestionImportItemDto> items) {
        int valid = (int) items.stream().filter(item -> Boolean.TRUE.equals(item.valid())).count();
        return new QuestionImportPreviewResponse(items.size(), valid, items.size() - valid, items);
    }
}
