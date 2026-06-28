package com.learningnote.api.dto;

import com.learningnote.domain.SkillItem;
import com.learningnote.domain.SkillLevel;
import com.learningnote.domain.SkillStatus;

import java.time.OffsetDateTime;

public record SkillResponse(
        Long id,
        Long userId,
        String name,
        String category,
        String description,
        SkillLevel level,
        SkillStatus status,
        String proofQuestion,
        String proofAnswer,
        Integer confidence,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt,
        boolean isDeleted
) {
    public static SkillResponse from(SkillItem skill) {
        return new SkillResponse(
                skill.getId(),
                skill.getUser().getId(),
                skill.getName(),
                skill.getCategory(),
                skill.getDescription(),
                skill.getLevel(),
                skill.getStatus(),
                skill.getProofQuestion(),
                skill.getProofAnswer(),
                skill.getConfidence(),
                skill.getCreatedAt(),
                skill.getUpdatedAt(),
                skill.isDeleted()
        );
    }
}
