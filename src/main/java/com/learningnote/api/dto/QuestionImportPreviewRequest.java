package com.learningnote.api.dto;

public record QuestionImportPreviewRequest(
        Long topicId,
        Long referenceNoteId
) {}
