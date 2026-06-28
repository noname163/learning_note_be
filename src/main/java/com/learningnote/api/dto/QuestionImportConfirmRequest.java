package com.learningnote.api.dto;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record QuestionImportConfirmRequest(
        Long topicId,
        Long referenceNoteId,
        @NotEmpty(message = "Items are required")
        List<QuestionImportItemDto> items
) {}
