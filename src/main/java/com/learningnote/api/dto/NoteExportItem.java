package com.learningnote.api.dto;

import com.learningnote.domain.Note;
import com.learningnote.domain.NoteDifficulty;

import java.time.OffsetDateTime;
import java.util.List;

public record NoteExportItem(
        Long id,
        Long topicId,
        String topicTitle,
        String title,
        String content,
        String summary,
        NoteDifficulty difficulty,
        String sourceUrl,
        List<String> tags,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
    public static NoteExportItem from(Note note) {
        return new NoteExportItem(
                note.getId(),
                note.getTopic().getId(),
                note.getTopic().getTitle(),
                note.getTitle(),
                note.getContent(),
                note.getSummary(),
                note.getDifficulty(),
                note.getSourceUrl(),
                note.getTags().stream().map(tag -> tag.getName()).toList(),
                note.getCreatedAt(),
                note.getUpdatedAt()
        );
    }
}
