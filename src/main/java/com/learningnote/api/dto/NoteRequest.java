package com.learningnote.api.dto;

import com.learningnote.domain.NoteDifficulty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record NoteRequest(
        @NotNull(message = "Topic is required")
        Long topicId,

        @NotBlank(message = "Title is required")
        @Size(max = 200, message = "Title must be at most 200 characters")
        String title,

        String content,
        String summary,

        @NotNull(message = "Difficulty is required")
        NoteDifficulty difficulty,

        String sourceUrl,

        List<String> tags,

        Long templateId
) {
    public NoteRequest(Long topicId, String title, String content, String summary, NoteDifficulty difficulty, String sourceUrl, List<String> tags) {
        this(topicId, title, content, summary, difficulty, sourceUrl, tags, null);
    }
}
