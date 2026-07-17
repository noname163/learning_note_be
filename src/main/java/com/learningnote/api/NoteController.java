package com.learningnote.api;

import com.learningnote.api.dto.ImportResultResponse;
import com.learningnote.api.dto.MarkdownImportRequest;
import com.learningnote.api.dto.NoteRequest;
import com.learningnote.api.dto.NoteResponse;
import com.learningnote.api.dto.NoteTagRequest;
import com.learningnote.api.dto.NotesExportResponse;
import com.learningnote.api.dto.NotesImportRequest;
import com.learningnote.api.dto.PageResponse;
import com.learningnote.api.dto.QuestionImportConfirmRequest;
import com.learningnote.api.dto.QuestionImportPreviewResponse;
import com.learningnote.api.dto.QuestionRequest;
import com.learningnote.api.dto.QuestionResponse;
import com.learningnote.domain.NoteDifficulty;
import com.learningnote.service.NoteService;
import com.learningnote.service.QuestionImportService;
import com.learningnote.service.QuestionService;
import com.learningnote.service.QuestionTemplateService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/notes")
public class NoteController {
    private final NoteService service;
    private final QuestionService questionService;
    private final QuestionImportService importService;
    private final QuestionTemplateService templateService;

    public NoteController(NoteService service, QuestionService questionService,
                          QuestionImportService importService, QuestionTemplateService templateService) {
        this.service = service;
        this.questionService = questionService;
        this.importService = importService;
        this.templateService = templateService;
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

    @PostMapping("/{id}/create-template")
    @ResponseStatus(HttpStatus.CREATED)
    com.learningnote.api.dto.TemplateResponse createTemplate(@PathVariable long id, @Valid @RequestBody com.learningnote.api.dto.CreateTemplateFromExistingRequest request) {
        return service.createTemplate(id, request);
    }

    @PostMapping("/{id}/questions")
    @ResponseStatus(HttpStatus.CREATED)
    QuestionResponse createQuestion(@PathVariable long id, @Valid @RequestBody QuestionRequest request) {
        return questionService.createForNote(id, request);
    }

    @GetMapping("/{id}/questions/import/template")
    ResponseEntity<String> questionTemplate(@PathVariable long id, @RequestParam(defaultValue = "csv") String format) {
        if ("json".equalsIgnoreCase(format)) {
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_JSON)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"questions-template.json\"")
                    .body(templateService.jsonTemplate());
        }
        if ("csv".equalsIgnoreCase(format)) {
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"questions-template.csv\"")
                    .body(templateService.csvTemplate());
        }
        throw new IllegalArgumentException("Template format must be csv or json");
    }

    @PostMapping(value = "/{id}/questions/import/preview", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    QuestionImportPreviewResponse previewQuestionsImport(@PathVariable long id, @RequestParam MultipartFile file) {
        return importService.previewForNote(id, file);
    }

    @PostMapping("/{id}/questions/import/confirm")
    java.util.List<QuestionResponse> confirmQuestionsImport(@PathVariable long id,
                                                            @Valid @RequestBody QuestionImportConfirmRequest request) {
        return importService.confirmForNote(id, request);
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
