package com.learningnote.api.dto;

import com.learningnote.domain.Note;
import com.learningnote.domain.NoteDifficulty;
import com.learningnote.domain.EditorType;

import java.time.OffsetDateTime;
import java.util.List;

public record NoteResponse(
        Long id,
        Long userId,
        Long topicId,
        String topicTitle,
        String title,
        String content,
        EditorType contentEditorType,
        String summary,
        EditorType summaryEditorType,
        NoteDifficulty difficulty,
        String sourceUrl,
        List<TagResponse> tags,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt,
        boolean isDeleted
) {
    public NoteResponse(Long id, Long userId, Long topicId, String topicTitle, String title, String content, String summary,
                        NoteDifficulty difficulty, String sourceUrl, List<TagResponse> tags,
                        OffsetDateTime createdAt, OffsetDateTime updatedAt, boolean isDeleted) {
        this(id, userId, topicId, topicTitle, title, content, EditorType.MARKDOWN, summary, EditorType.MARKDOWN,
                difficulty, sourceUrl, tags, createdAt, updatedAt, isDeleted);
    }

    public static NoteResponse from(Note note) {
        return new NoteResponse(
                note.getId(),
                note.getUser().getId(),
                note.getTopic().getId(),
                note.getTopic().getTitle(),
                note.getTitle(),
                note.getContent(),
                note.getContentEditorType(),
                note.getSummary(),
                note.getSummaryEditorType(),
                note.getDifficulty(),
                note.getSourceUrl(),
                note.getTags().stream().map(TagResponse::from).toList(),
                note.getCreatedAt(),
                note.getUpdatedAt(),
                note.isDeleted()
        );
    }
}
