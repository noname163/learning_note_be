package com.learningnote.api.dto;

import jakarta.validation.constraints.Size;

public record DuplicateTemplateRequest(@Size(max = 255) String name) {}
