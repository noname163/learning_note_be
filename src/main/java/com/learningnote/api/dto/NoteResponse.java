package com.learningnote.api.dto;

import com.learningnote.domain.Note;
import com.learningnote.domain.NoteDifficulty;

import java.time.OffsetDateTime;
import java.util.List;

public record NoteResponse(
        Long id,
        Long userId,
        Long topicId,
        String topicTitle,
        String title,
        String content,
        String summary,
        NoteDifficulty difficulty,
        String sourceUrl,
        List<TagResponse> tags,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt,
        boolean isDeleted
) {
    public static NoteResponse from(Note note) {
        return new NoteResponse(
                note.getId(),
                note.getUser().getId(),
                note.getTopic().getId(),
                note.getTopic().getTitle(),
                note.getTitle(),
                note.getContent(),
                note.getSummary(),
                note.getDifficulty(),
                note.getSourceUrl(),
                note.getTags().stream().map(TagResponse::from).toList(),
                note.getCreatedAt(),
                note.getUpdatedAt(),
                note.isDeleted()
        );
    }
}
