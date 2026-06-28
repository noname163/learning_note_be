package com.learningnote.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record NotesImportRequest(
        @NotEmpty(message = "Notes are required")
        @Valid
        List<NoteExportItem> notes
) {}
