package com.learningnote.api;

import com.learningnote.api.dto.ImportResultResponse;
import com.learningnote.api.dto.MarkdownImportRequest;
import com.learningnote.api.dto.NoteRequest;
import com.learningnote.api.dto.NoteResponse;
import com.learningnote.api.dto.NoteTagRequest;
import com.learningnote.api.dto.NotesExportResponse;
import com.learningnote.api.dto.NotesImportRequest;
import com.learningnote.api.dto.PageResponse;
import com.learningnote.api.dto.QuestionRequest;
import com.learningnote.api.dto.QuestionResponse;
import com.learningnote.domain.NoteDifficulty;
import com.learningnote.service.NoteService;
import com.learningnote.service.QuestionService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notes")
public class NoteController {
    private final NoteService service;
    private final QuestionService questionService;

    public NoteController(NoteService service, QuestionService questionService) {
        this.service = service;
        this.questionService = questionService;
    }

    @GetMapping
    PageResponse<NoteResponse> search(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Long topicId,
            @RequestParam(required = false) Long tagId,
            @RequestParam(required = false) NoteDifficulty difficulty,
            @PageableDefault(size = 10, sort = "updatedAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return PageResponse.from(service.search(q, topicId, tagId, difficulty, pageable));
    }

    @GetMapping("/{id}")
    NoteResponse get(@PathVariable long id) {
        return service.get(id);
    }

    @GetMapping("/{id}/questions")
    java.util.List<QuestionResponse> questions(@PathVariable long id) {
        return questionService.list(id);
    }

    @GetMapping("/export")
    NotesExportResponse exportAll() {
        return service.exportAll();
    }

    @PostMapping("/import")
    ImportResultResponse importJson(@Valid @RequestBody NotesImportRequest request) {
        return service.importJson(request);
    }

    @PostMapping("/import/markdown")
    ImportResultResponse importMarkdown(@Valid @RequestBody MarkdownImportRequest request) {
        return service.importMarkdown(request);
    }

    @GetMapping(value = "/{id}/export.md", produces = "text/markdown")
    ResponseEntity<String> exportMarkdown(@PathVariable long id) {
        return ResponseEntity.ok()
                .contentType(MediaType.valueOf("text/markdown"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"note-" + id + ".md\"")
                .body(service.exportMarkdown(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    NoteResponse create(@Valid @RequestBody NoteRequest request) {
        return service.create(request);
    }

    @PostMapping("/{id}/questions")
    @ResponseStatus(HttpStatus.CREATED)
    QuestionResponse createQuestion(@PathVariable long id, @Valid @RequestBody QuestionRequest request) {
        return questionService.createForNote(id, request);
    }

    @PutMapping("/{id}")
    NoteResponse update(@PathVariable long id, @Valid @RequestBody NoteRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable long id) {
        service.delete(id);
    }

    @PostMapping("/{id}/tags")
    NoteResponse addTags(@PathVariable long id, @RequestBody NoteTagRequest request) {
        return service.addTags(id, request);
    }

    @DeleteMapping("/{id}/tags/{tagId}")
    NoteResponse removeTag(@PathVariable long id, @PathVariable long tagId) {
        return service.removeTag(id, tagId);
    }
}
