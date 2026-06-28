package com.learningnote.api.dto;

import java.time.LocalDate;
import java.util.List;

public record StudyMinutesSummary(
        LocalDate startDate,
        LocalDate endDate,
        long totalMinutes,
        List<StudyMinutesByDate> days
) {}
