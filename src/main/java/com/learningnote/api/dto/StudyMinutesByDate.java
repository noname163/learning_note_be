package com.learningnote.api.dto;

import java.time.LocalDate;

public record StudyMinutesByDate(
        LocalDate date,
        long minutes
) {}
