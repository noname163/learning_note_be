package com.learningnote.api.dto;

import jakarta.validation.constraints.NotBlank;

public record MarkdownImportRequest(
        Long topicId,
        String topicTitle,

        @NotBlank(message = "Markdown content is required")
        String markdown
) {}
