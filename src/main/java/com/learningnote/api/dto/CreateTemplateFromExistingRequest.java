package com.learningnote.api.dto;
import jakarta.validation.constraints.*;
public record CreateTemplateFromExistingRequest(@NotBlank @Size(max=255) String name,String description,boolean removeExistingContent) {}
