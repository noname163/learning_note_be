package com.learningnote.api.dto;

import com.learningnote.domain.LearnNavigationDirection;

public record LearnSessionNavigateRequest(
        LearnNavigationDirection direction,
        Integer position
) {}
