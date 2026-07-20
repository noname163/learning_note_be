package com.learningnote.api.dto;

import com.learningnote.domain.EditorType;
import java.util.List;

public record EditorContentConversionResponse(
        EditorType sourceType,
        EditorType targetType,
        String convertedContent,
        List<String> warnings
) {
}
