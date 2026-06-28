package com.learningnote.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TagRequest(
        @NotBlank(message = "Tag name is required")
        @Size(max = 60, message = "Tag name must be at most 60 characters")
        String name
) {}
