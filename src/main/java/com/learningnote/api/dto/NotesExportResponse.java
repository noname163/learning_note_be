package com.learningnote.api.dto;

import java.time.OffsetDateTime;
import java.util.List;

public record NotesExportResponse(
        String type,
        int version,
        OffsetDateTime exportedAt,
        List<NoteExportItem> notes
) {}
