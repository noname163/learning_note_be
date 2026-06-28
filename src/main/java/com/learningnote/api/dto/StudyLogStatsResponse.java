package com.learningnote.api.dto;

public record StudyLogStatsResponse(
        long todayMinutes,
        long weekMinutes,
        int streakDays
) {}
