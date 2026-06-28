package com.learningnote.api.dto;

import com.learningnote.domain.Tag;

import java.time.OffsetDateTime;

public record TagResponse(
        Long id,
        Long userId,
        String name,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
    public static TagResponse from(Tag tag) {
        return new TagResponse(
                tag.getId(),
                tag.getUser().getId(),
                tag.getName(),
                tag.getCreatedAt(),
                tag.getUpdatedAt()
        );
    }
}
