package com.learningnote.api.dto;

import java.util.List;

public record ImportResultResponse(
        int imported,
        int skipped,
        int failed,
        List<String> messages
) {}
