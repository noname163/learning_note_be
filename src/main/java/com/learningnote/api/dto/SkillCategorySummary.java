package com.learningnote.api.dto;

public record SkillCategorySummary(
        String category,
        long total,
        long completed,
        int progress
) {
    public static SkillCategorySummary of(String category, long total, long completed) {
        int progress = total == 0 ? 0 : Math.round((completed * 100f) / total);
        return new SkillCategorySummary(category, total, completed, progress);
    }
}
