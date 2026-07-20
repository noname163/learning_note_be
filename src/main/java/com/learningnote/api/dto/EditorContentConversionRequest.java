package com.learningnote.api.dto;

import com.learningnote.domain.EditorType;
import jakarta.validation.constraints.NotNull;

public record EditorContentConversionRequest(
        @NotNull EditorType sourceType,
        @NotNull EditorType targetType,
        String content
) {
}
