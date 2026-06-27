package com.learningnote.api.dto;

import com.learningnote.domain.LearningTopic;
import com.learningnote.domain.TopicPriority;
import com.learningnote.domain.TopicStatus;

import java.time.LocalDate;
import java.time.OffsetDateTime;

public record TopicResponse(
        Long id,
        Long userId,
        String title,
        String description,
        TopicPriority priority,
        TopicStatus status,
        LocalDate targetDate,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt,
        boolean isDeleted
) {
    public static TopicResponse from(LearningTopic topic) {
        return new TopicResponse(
                topic.getId(),
                topic.getUser().getId(),
                topic.getTitle(),
                topic.getDescription(),
                topic.getPriority(),
                topic.getStatus(),
                topic.getTargetDate(),
                topic.getCreatedAt(),
                topic.getUpdatedAt(),
                topic.isDeleted()
        );
    }
}
