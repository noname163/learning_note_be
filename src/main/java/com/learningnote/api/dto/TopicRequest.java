package com.learningnote.api.dto;

import com.learningnote.domain.TopicPriority;
import com.learningnote.domain.TopicStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record TopicRequest(
        @NotBlank(message = "Title is required")
        @Size(max = 150, message = "Title must be at most 150 characters")
        String title,

        String description,

        @NotNull(message = "Priority is required")
        TopicPriority priority,

        @NotNull(message = "Status is required")
        TopicStatus status,

        LocalDate targetDate,

        Long templateId
) {
    public TopicRequest(String title, String description, TopicPriority priority, TopicStatus status, LocalDate targetDate) {
        this(title, description, priority, status, targetDate, null);
    }
}
